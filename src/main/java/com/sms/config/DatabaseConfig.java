package com.sms.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * DatabaseConfig — Explicit HikariCP connection pool configuration.
 * ─────────────────────────────────────────────────────────────────
 * Why explicit config instead of relying on Spring Boot auto-config?
 *  1. Project requirement: JDBC connection must be clearly visible.
 *  2. Full control over every pool parameter.
 *  3. Named pool ("SMS-HikariPool") appears in logs — easy to trace.
 *  4. JdbcTemplate bean is declared here so it's obvious it uses
 *     THIS pool, not some auto-configured fallback.
 *
 * Connection flow:
 *   App Code → JdbcTemplate → HikariCP Pool → PostgreSQL Driver → DB
 */
@Configuration
@Slf4j
public class DatabaseConfig {

    // ── Datasource coordinates ────────────────────────────────────────────
    @Value("${spring.datasource.url}")
    private String jdbcUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.datasource.driver-class-name}")
    private String driverClassName;

    // ── Pool tuning knobs ─────────────────────────────────────────────────
    @Value("${spring.datasource.hikari.pool-name:SMS-HikariPool}")
    private String poolName;

    @Value("${spring.datasource.hikari.maximum-pool-size:10}")
    private int maxPoolSize;

    @Value("${spring.datasource.hikari.minimum-idle:3}")
    private int minIdle;

    @Value("${spring.datasource.hikari.idle-timeout:600000}")
    private long idleTimeout;

    @Value("${spring.datasource.hikari.max-lifetime:1800000}")
    private long maxLifetime;

    @Value("${spring.datasource.hikari.connection-timeout:30000}")
    private long connectionTimeout;

    @Value("${spring.datasource.hikari.connection-test-query:SELECT 1}")
    private String testQuery;

    // ─────────────────────────────────────────────────────────────────────

    /**
     * Primary DataSource bean — HikariCP pool connecting to PostgreSQL.
     * Marked @Primary so JPA and JdbcTemplate both use this pool.
     */
    @Bean
    @Primary
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();

        // ── JDBC connection settings ──────────────────────────────────────
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName(driverClassName);

        // ── Pool settings ─────────────────────────────────────────────────
        config.setPoolName(poolName);
        config.setMaximumPoolSize(maxPoolSize);
        config.setMinimumIdle(minIdle);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);
        config.setConnectionTimeout(connectionTimeout);
        config.setConnectionTestQuery(testQuery);
        config.setAutoCommit(true);

        // ── PostgreSQL-specific optimisations ─────────────────────────────
        // Reuse server-side prepared statements across connections
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        // Use server-side prepared statements (faster for repeated queries)
        config.addDataSourceProperty("useServerPrepStmts", "true");

        HikariDataSource ds = new HikariDataSource(config);

        log.info("=== HikariCP pool '{}' initialised → {} ===",
                poolName, jdbcUrl);
        log.info("=== Pool size: min-idle={}, max={} ===",
                minIdle, maxPoolSize);

        return ds;
    }

    /**
     * JdbcTemplate bean — Spring's JDBC abstraction layer.
     * Uses the HikariCP DataSource above.
     * Injected into all *JdbcDao classes for safe, clean SQL execution.
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        JdbcTemplate template = new JdbcTemplate(dataSource);
        // Fetch size hint for large result sets (PostgreSQL cursor behaviour)
        template.setFetchSize(50);
        return template;
    }
}