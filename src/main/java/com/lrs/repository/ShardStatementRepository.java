package com.lrs.repository;

import com.lrs.config.ShardRouter;
import com.lrs.model.Statement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Repository tự viết shard routing.
 *
 * Mỗi method đều:
 * 1. Tính shard index từ actorId
 * 2. Lấy đúng DataSource
 * 3. Tạo JdbcTemplate từ DataSource đó
 * 4. Chạy query
 */
@Repository
public class ShardStatementRepository {

    private final ShardRouter shardRouter;

    public ShardStatementRepository(ShardRouter shardRouter) {
        this.shardRouter = shardRouter;
    }

    // ===== WRITE — đến đúng shard =====

    public Statement save(Statement stmt) {
        int shardKey = shardRouter.getShardIndex(stmt.getActorId());
        stmt.setShardKey(shardKey);

        DataSource ds = shardRouter.getDataSource(stmt.getActorId());
        JdbcTemplate jdbc = new JdbcTemplate(ds);

        String sql = """
            INSERT INTO statements
                (actor_id, actor_name, verb_id, object_id, timestamp, shard_key)
            VALUES (?, ?, ?, ?, ?, ?)
            RETURNING id
            """;

        UUID id = jdbc.queryForObject(sql, UUID.class,
            stmt.getActorId(),
            stmt.getActorName(),
            stmt.getVerbId(),
            stmt.getObjectId(),
            stmt.getTimestamp(),
            shardKey
        );
        stmt.setId(id);
        return stmt;
    }

    // ===== READ theo actor — chỉ query 1 shard =====

    public List<Statement> findByActorId(String actorId) {
        DataSource ds = shardRouter.getDataSource(actorId);
        JdbcTemplate jdbc = new JdbcTemplate(ds);

        String sql = """
            SELECT * FROM statements
            WHERE actor_id = ?
            ORDER BY timestamp DESC
            """;

        return jdbc.query(sql, statementRowMapper(), actorId);
    }

    // ===== READ tất cả — scatter-gather: query cả 3 shard rồi gộp =====

    public List<Statement> findAll(int limit) {
        List<Statement> result = new ArrayList<>();

        // Query song song tất cả shard rồi gộp lại
        // (production nên dùng CompletableFuture để chạy song song)
        for (Map.Entry<Integer, DataSource> entry
                : shardRouter.getAllDataSources().entrySet()) {

            JdbcTemplate jdbc = new JdbcTemplate(entry.getValue());
            String sql = """
                SELECT * FROM statements
                ORDER BY timestamp DESC
                LIMIT ?
                """;
            result.addAll(jdbc.query(sql, statementRowMapper(), limit));
        }

        // Sắp xếp lại sau khi gộp từ 3 shard
        result.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
        return result.size() > limit ? result.subList(0, limit) : result;
    }

    // ===== Đếm rows mỗi shard — để demo phân phối =====

    public List<String> getShardStats() {
        List<String> stats = new ArrayList<>();
        shardRouter.getAllDataSources().forEach((shardIndex, ds) -> {
            JdbcTemplate jdbc = new JdbcTemplate(ds);
            Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM statements", Long.class);
            stats.add("Shard-%d: %d rows".formatted(shardIndex, count));
        });
        return stats;
    }

    // ===== RowMapper =====

    private RowMapper<Statement> statementRowMapper() {
        return (rs, rowNum) -> {
            Statement s = new Statement();
            s.setId(UUID.fromString(rs.getString("id")));
            s.setActorId(rs.getString("actor_id"));
            s.setActorName(rs.getString("actor_name"));
            s.setVerbId(rs.getString("verb_id"));
            s.setObjectId(rs.getString("object_id"));
            s.setShardKey(rs.getInt("shard_key"));
            s.setTimestamp(rs.getObject("timestamp",
                java.time.OffsetDateTime.class));
            return s;
        };
    }
}
