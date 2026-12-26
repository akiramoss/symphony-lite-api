package com.symphony.symphony_lite_api;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.util.StreamUtils;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MigrationTests extends ApiTest {

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    Environment environment;

    @Autowired
    PostgreSQLContainer postgres;

    @Test
    @DisplayName("DEC-DB-001 una base vacía se crea con las migraciones de Flyway, empezando por V1")
    void emptyDatabaseIsBuiltByTheMigrations() {
        List<String> applied = jdbc.queryForList(
                "SELECT version FROM flyway_schema_history WHERE success AND type = 'SQL' ORDER BY installed_rank",
                String.class);
        assertThat(applied).first().isEqualTo("1");
    }

    @Test
    @DisplayName("DEC-DB-001 Hibernate solo valida el esquema, no lo cambia")
    void hibernateOnlyValidates() {
        assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
    }

    @Test
    @DisplayName("DEC-DB-001 una base que ya creó Hibernate, como la de Render, se marca en V1 sin tocar sus datos")
    void existingHibernateDatabaseIsBaselined() throws Exception {
        jdbc.execute("CREATE DATABASE existing_hibernate_db");
        String url = postgres.getJdbcUrl().replace("/" + postgres.getDatabaseName(), "/existing_hibernate_db");
        var existing = new DriverManagerDataSource(url, postgres.getUsername(), postgres.getPassword());
        var existingJdbc = new JdbcTemplate(existing);
        try (var schema = getClass().getResourceAsStream("/db/hibernate-schema-2026-12.sql")) {
            existingJdbc.execute(StreamUtils.copyToString(schema, StandardCharsets.UTF_8));
        }
        existingJdbc.update("INSERT INTO users (username, email, password_hash) VALUES ('ana', 'ana@example.com', 'x')");

        Flyway.configure()
                .dataSource(existing)
                .locations("classpath:db/migration")
                .baselineOnMigrate(environment.getProperty("spring.flyway.baseline-on-migrate", Boolean.class, false))
                .baselineVersion(environment.getProperty("spring.flyway.baseline-version", "1"))
                .load()
                .migrate();

        assertThat(existingJdbc.queryForObject(
                "SELECT type FROM flyway_schema_history WHERE version = '1'", String.class)).isEqualTo("BASELINE");
        assertThat(existingJdbc.queryForObject("SELECT count(*) FROM users", Integer.class)).isEqualTo(1);
    }
}
