package ec.edu.uce.skillcheck.core.evaluation.adapter.out.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.uce.skillcheck.core.attempt.domain.AttemptStatus;
import ec.edu.uce.skillcheck.core.evaluation.application.port.out.AttemptSnapshot;
import ec.edu.uce.skillcheck.core.evaluation.application.port.out.EvaluationRepository;
import ec.edu.uce.skillcheck.core.evaluation.application.port.out.ScoreRecord;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * JDBC adapter of the evaluation engine.
 *
 * <p>It reads and updates the {@code attempts} table owned by the attempt module without importing
 * its domain classes, and writes the {@code scores} table of {@code V6}.</p>
 */
@Repository
public class JdbcEvaluationRepository implements EvaluationRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcEvaluationRepository(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<AttemptSnapshot> findAttempt(UUID attemptId) {
        List<AttemptSnapshot> rows = jdbcTemplate.query(
                """
                SELECT id, user_id, language, status, audio_object_key, duration_ms
                FROM attempts
                WHERE id = ?
                """,
                (resultSet, rowNumber) -> new AttemptSnapshot(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("user_id"),
                        resultSet.getString("language"),
                        AttemptStatus.valueOf(resultSet.getString("status")),
                        resultSet.getString("audio_object_key"),
                        resultSet.getObject("duration_ms", Integer.class)),
                attemptId);
        return rows.stream().findFirst();
    }

    @Override
    public void updateStatus(UUID attemptId, AttemptStatus status) {
        jdbcTemplate.update(
                "UPDATE attempts SET status = ?, updated_at = now() WHERE id = ?",
                status.name(),
                attemptId);
    }

    @Override
    public boolean scoreExists(UUID attemptId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM scores WHERE attempt_id = ?", Integer.class, attemptId);
        return count != null && count > 0;
    }

    @Override
    public void saveScore(ScoreRecord score) {
        jdbcTemplate.update(
                """
                INSERT INTO scores (
                    attempt_id, total, rank, duration_score, filler_score, clarity_score,
                    word_count, fillers_per_100, transcript, tip, stt_method, llm_method,
                    prompt_version, rubric_version, fillers_confirmed_json, clarity_json, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (attempt_id) DO NOTHING
                """,
                score.attemptId(),
                score.total(),
                score.rank().name(),
                score.durationScore(),
                score.fillerScore(),
                score.clarityScore(),
                score.wordCount(),
                BigDecimal.valueOf(score.fillersPer100()),
                score.transcript(),
                score.tip(),
                score.sttMethod(),
                score.llmMethod(),
                score.promptVersion(),
                score.rubricVersion(),
                toJson(score.fillersConfirmed()),
                toJson(score.clarity()),
                Timestamp.from(score.createdAt()));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("The score details could not be serialized.", ex);
        }
    }
}
