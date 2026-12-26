package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Temporary: prints the schema Hibernate creates today, to write the first Flyway migration from it. */
class SchemaDumpTests extends ApiTest {

    @Autowired
    PostgreSQLContainer postgres;

    @Test
    void printSchema() throws Exception {
        var dump = postgres.execInContainer("pg_dump", "-U", postgres.getUsername(), "-d", postgres.getDatabaseName(),
                "--schema-only", "--no-owner", "--no-privileges", "--no-comments");
        System.out.println("=====SCHEMA-BEGIN=====");
        System.out.println(dump.getStdout());
        System.out.println("=====SCHEMA-END=====");
    }
}
