package com.lrs.config;

import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;

/**
 * ShardRouter — trái tim của sharding.
 *
 * Cách hoạt động:
 *   shardKey = Math.abs(actorId.hashCode()) % 3
 *   → trả về DataSource tương ứng
 *
 * Ví dụ:
 *   actorId = "user-123" → hashCode = 99162322 → % 3 = 1 → shard-1
 *   actorId = "user-456" → hashCode = 99162625 → % 3 = 0 → shard-0
 */
@Component
public class ShardRouter {

    private static final int SHARD_COUNT = 3;

    private final Map<Integer, DataSource> shardDataSources;

    public ShardRouter(Map<Integer, DataSource> shardDataSources) {
        this.shardDataSources = shardDataSources;
    }

    /**
     * Tính shard index từ actorId.
     * Dùng Math.abs để tránh số âm khi hashCode âm.
     */
    public int getShardIndex(String actorId) {
        return Math.abs(actorId.hashCode()) % SHARD_COUNT;
    }

    /**
     * Lấy DataSource đúng cho actorId này.
     */
    public DataSource getDataSource(String actorId) {
        int shardIndex = getShardIndex(actorId);
        return shardDataSources.get(shardIndex);
    }

    /**
     * Lấy tất cả DataSource — dùng khi cần query tất cả shard (scatter-gather).
     */
    public Map<Integer, DataSource> getAllDataSources() {
        return shardDataSources;
    }

    public int getShardCount() {
        return SHARD_COUNT;
    }
}
