package com.lrs.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Cấu hình 3 DataSource — mỗi cái trỏ đến 1 PostgreSQL shard riêng.
 * ShardRouter sẽ chọn DataSource dựa trên actor_id % 3.
 */
@Configuration
public class ShardDataSourceConfig {

    @Value("${shard0.url}")
    private String shard0Url;

    @Value("${shard1.url}")
    private String shard1Url;

    @Value("${shard2.url}")
    private String shard2Url;

    @Value("${db.username}")
    private String username;

    @Value("${db.password}")
    private String password;

    @Bean
    public Map<Integer, DataSource> shardDataSources() {
        Map<Integer, DataSource> map = new HashMap<>();
        map.put(0, buildDataSource(shard0Url, "shard-0-pool"));
        map.put(1, buildDataSource(shard1Url, "shard-1-pool"));
        map.put(2, buildDataSource(shard2Url, "shard-2-pool"));
        return map;
    }

    private DataSource buildDataSource(String url, String poolName) {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setPoolName(poolName);
        ds.setMaximumPoolSize(10);
        ds.setMinimumIdle(2);
        ds.setConnectionTimeout(3000);
        return ds;
    }
}
