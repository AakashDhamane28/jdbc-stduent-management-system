package com.sms.controller;

import com.sms.dto.ApiResponse;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DatabaseHealthController — Live JDBC connection and HikariCP pool diagnostics.
 * ────────────────────────────────────────────────────────────────────────────────
 * Endpoints:
 *  GET /api/db/health    — Ping the DB, confirm JDBC works, show pool stats
 *  GET /api/db/pool      — HikariCP pool metrics only
 *
 * These are admin-only endpoints useful for:
 *  1. Verifying the PostgreSQL JDBC connection is alive
 *  2. Showing the project leader live HikariCP pool stats
 *  3. Debugging connection issues during development
 */
@RestController
@RequestMapping("/api/db")
@RequiredArgsConstructor
@Slf4j
public class DatabaseHealthController {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    /**
     * Full health check:
     *  - Executes a real SQL query via JDBC (SELECT version())
     *  - Returns HikariCP pool stats
     *  - Confirms connection is alive and pool is healthy
     */
    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> info = new LinkedHashMap<>();
        long start = System.currentTimeMillis();

        try {
            // ── 1. Verify JDBC connection with a live query ────────────────
            String dbVersion = jdbcTemplate.queryForObject(
                    "SELECT version()", String.class);
            long responseMs = System.currentTimeMillis() - start;

            info.put("status",          "UP ✅");
            info.put("database",        "PostgreSQL");
            info.put("jdbcDriver",      "org.postgresql.Driver");
            info.put("dbVersion",       dbVersion);
            info.put("queryResponseMs", responseMs + " ms");

            // ── 2. HikariCP pool statistics ────────────────────────────────
            info.put("pool", getPoolStats());

            log.info("[DB-HEALTH] PostgreSQL JDBC connection verified in {}ms", responseMs);
            return ApiResponse.ok("Database connection healthy", info);

        } catch (Exception e) {
            log.error("[DB-HEALTH] Connection failed: {}", e.getMessage());
            info.put("status", "DOWN ❌");
            info.put("error",  e.getMessage());
            return ApiResponse.error("Database connection failed: " + e.getMessage());
        }
    }

    /**
     * HikariCP pool metrics only — useful for monitoring connection usage.
     */
    @GetMapping("/pool")
    public ApiResponse<Map<String, Object>> poolStats() {
        try {
            Map<String, Object> stats = getPoolStats();
            return ApiResponse.ok("Pool stats retrieved", stats);
        } catch (Exception e) {
            return ApiResponse.error("Could not retrieve pool stats: " + e.getMessage());
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Map<String, Object> getPoolStats() {
        Map<String, Object> pool = new LinkedHashMap<>();

        if (dataSource instanceof HikariDataSource hikari) {
            HikariPoolMXBean mxBean = hikari.getHikariPoolMXBean();
            pool.put("poolName",           hikari.getPoolName());
            pool.put("jdbcUrl",            hikari.getJdbcUrl());
            pool.put("maximumPoolSize",    hikari.getMaximumPoolSize());
            pool.put("minimumIdle",        hikari.getMinimumIdle());
            pool.put("connectionTimeout",  hikari.getConnectionTimeout() + " ms");
            pool.put("idleTimeout",        hikari.getIdleTimeout() + " ms");
            pool.put("maxLifetime",        hikari.getMaxLifetime() + " ms");

            if (mxBean != null) {
                // Live runtime stats from the pool
                pool.put("activeConnections",  mxBean.getActiveConnections());
                pool.put("idleConnections",    mxBean.getIdleConnections());
                pool.put("totalConnections",   mxBean.getTotalConnections());
                pool.put("threadsAwaitingConnection", mxBean.getThreadsAwaitingConnection());
            }
        } else {
            pool.put("note", "DataSource is not HikariCP — pool stats unavailable");
        }
        return pool;
    }
}