package ec.edu.uce.skillcheck.core.realtime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.uce.skillcheck.core.attempt.domain.AttemptStatus;
import ec.edu.uce.skillcheck.core.attempt.domain.AttemptStatusChangedEvent;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;

class AttemptStatusWebSocketHandlerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JwtDecoder decoder = mock(JwtDecoder.class);
    private final AttemptStatusWebSocketHandler handler =
            new AttemptStatusWebSocketHandler(objectMapper, decoder);

    @AfterEach
    void shutdown() {
        handler.shutdown();
    }

    private static WebSocketSession session(String id) {
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn(id);
        when(session.isOpen()).thenReturn(true);
        return session;
    }

    private static Jwt token(String subject) {
        return Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(subject)
                .build();
    }

    @Test
    void authenticatesWithAValidTokenAndReceivesOwnEvents() throws Exception {
        WebSocketSession session = session("s1");
        handler.afterConnectionEstablished(session);
        when(decoder.decode("good")).thenReturn(token("user-1"));

        handler.handleTextMessage(session, new TextMessage("{\"type\":\"auth\",\"token\":\"good\"}"));
        handler.broadcast(new AttemptStatusChangedEvent(
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                "user-1",
                AttemptStatus.PROCESSING,
                50));

        ArgumentCaptor<WebSocketMessage<?>> message = ArgumentCaptor.forClass(WebSocketMessage.class);
        verify(session).sendMessage(message.capture());
        String payload = ((TextMessage) message.getValue()).getPayload();
        org.assertj.core.api.Assertions.assertThat(payload)
                .contains("\"status\":\"PROCESSING\"")
                .contains("\"progress\":50")
                .contains("00000000-0000-0000-0000-000000000001");
    }

    @Test
    void doesNotDeliverEventsOfAnotherUser() throws Exception {
        WebSocketSession session = session("s1");
        handler.afterConnectionEstablished(session);
        when(decoder.decode("good")).thenReturn(token("user-1"));
        handler.handleTextMessage(session, new TextMessage("{\"type\":\"auth\",\"token\":\"good\"}"));

        handler.broadcast(new AttemptStatusChangedEvent(
                UUID.randomUUID(), "user-2", AttemptStatus.SCORED, 100));

        verify(session, never()).sendMessage(any());
    }

    @Test
    void closesWith4401WhenTheTokenIsMissing() throws Exception {
        WebSocketSession session = session("s1");

        handler.handleTextMessage(session, new TextMessage("{\"type\":\"auth\"}"));

        verify(session).close(AttemptStatusWebSocketHandler.UNAUTHORIZED);
    }

    @Test
    void closesWith4401WhenTheTokenIsInvalid() throws Exception {
        WebSocketSession session = session("s1");
        when(decoder.decode("bad")).thenThrow(new JwtException("invalid"));

        handler.handleTextMessage(session, new TextMessage("{\"type\":\"auth\",\"token\":\"bad\"}"));

        verify(session).close(AttemptStatusWebSocketHandler.UNAUTHORIZED);
    }

    @Test
    void rejectsMessagesThatAreNotAnAuthFrame() throws Exception {
        WebSocketSession session = session("s1");

        handler.handleTextMessage(session, new TextMessage("{\"type\":\"attempt\",\"id\":\"1\"}"));

        verify(session).close(AttemptStatusWebSocketHandler.UNAUTHORIZED);
    }

    @Test
    void closesWhenNoDecoderIsConfigured() throws Exception {
        AttemptStatusWebSocketHandler withoutSecurity =
                new AttemptStatusWebSocketHandler(objectMapper, (JwtDecoder) null);
        WebSocketSession session = session("s1");
        withoutSecurity.afterConnectionEstablished(session);

        withoutSecurity.handleTextMessage(session, new TextMessage("{\"type\":\"auth\",\"token\":\"x\"}"));

        verify(session).close(AttemptStatusWebSocketHandler.UNAUTHORIZED);
        withoutSecurity.shutdown();
    }
}
