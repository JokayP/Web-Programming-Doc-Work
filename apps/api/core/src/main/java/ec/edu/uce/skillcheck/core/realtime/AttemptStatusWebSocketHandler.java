package ec.edu.uce.skillcheck.core.realtime;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.uce.skillcheck.core.attempt.domain.AttemptStatusChangedEvent;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Real-time channel of a single replica.
 *
 * <p>The client has five seconds to send {@code {"type":"auth","token":"..."}}. Tokens are validated
 * with the application {@link JwtDecoder}; when the security module is not present the decoder is
 * absent and every handshake is rejected with close code 4401.</p>
 *
 * <p>Limitation: an event is only delivered by the replica that processed the attempt. Clients must
 * fall back to polling {@code GET /api/v1/attempts/{id}} as documented in the module README.</p>
 */
@Component
public class AttemptStatusWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(AttemptStatusWebSocketHandler.class);

    static final CloseStatus UNAUTHORIZED = new CloseStatus(4401, "Unauthorized");
    private static final Duration AUTH_TIMEOUT = Duration.ofSeconds(5);

    private final ObjectMapper objectMapper;
    private final JwtDecoder jwtDecoder;
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, String> userBySession = new ConcurrentHashMap<>();
    private final Map<String, ScheduledFuture<?>> authTimeouts = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "ws-auth-timeout");
                thread.setDaemon(true);
                return thread;
            });

    @Autowired
    public AttemptStatusWebSocketHandler(
            ObjectMapper objectMapper, ObjectProvider<JwtDecoder> jwtDecoderProvider) {
        this(objectMapper, jwtDecoderProvider.getIfAvailable());
    }

    AttemptStatusWebSocketHandler(ObjectMapper objectMapper, JwtDecoder jwtDecoder) {
        this.objectMapper = objectMapper;
        this.jwtDecoder = jwtDecoder;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(), session);
        authTimeouts.put(session.getId(), scheduler.schedule(
                () -> closeIfUnauthenticated(session), AUTH_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        if (userBySession.containsKey(session.getId())) {
            return;
        }
        JsonNode payload;
        try {
            payload = objectMapper.readTree(message.getPayload());
        } catch (IOException ex) {
            closeUnauthorized(session);
            return;
        }

        if (!"auth".equals(payload.path("type").asText())) {
            closeUnauthorized(session);
            return;
        }
        String subject = verify(payload.path("token").asText(null));
        if (subject == null) {
            closeUnauthorized(session);
            return;
        }

        userBySession.put(session.getId(), subject);
        cancelTimeout(session.getId());
    }

    /**
     * Sends a status message only to the sessions of the owning user.
     */
    public void broadcast(AttemptStatusChangedEvent event) {
        String json;
        try {
            json = objectMapper.writeValueAsString(Map.of(
                    "attemptId", event.attemptId().toString(),
                    "status", event.status().name(),
                    "progress", event.progress()));
        } catch (IOException ex) {
            log.warn("A status message could not be serialized.");
            return;
        }

        for (Map.Entry<String, WebSocketSession> entry : sessions.entrySet()) {
            if (event.userId().equals(userBySession.get(entry.getKey()))) {
                send(entry.getValue(), json);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        userBySession.remove(session.getId());
        cancelTimeout(session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.warn("A WebSocket transport error closed one session.");
        closeUnauthorized(session);
    }

    @PreDestroy
    void shutdown() {
        scheduler.shutdownNow();
    }

    private String verify(String token) {
        if (jwtDecoder == null || token == null || token.isBlank()) {
            return null;
        }
        try {
            return jwtDecoder.decode(token).getSubject();
        } catch (JwtException | IllegalArgumentException ex) {
            return null;
        }
    }

    private void closeIfUnauthenticated(WebSocketSession session) {
        if (!userBySession.containsKey(session.getId())) {
            closeUnauthorized(session);
        }
    }

    private void closeUnauthorized(WebSocketSession session) {
        try {
            if (session.isOpen()) {
                session.close(UNAUTHORIZED);
            }
        } catch (IOException ex) {
            log.debug("A WebSocket session was already closed.");
        }
    }

    private void send(WebSocketSession session, String json) {
        try {
            if (!session.isOpen()) {
                return;
            }
            synchronized (session) {
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException ex) {
            log.warn("A status message could not be delivered to one session.");
            closeUnauthorized(session);
        }
    }

    private void cancelTimeout(String sessionId) {
        ScheduledFuture<?> timeout = authTimeouts.remove(sessionId);
        if (timeout != null) {
            timeout.cancel(false);
        }
    }
}
