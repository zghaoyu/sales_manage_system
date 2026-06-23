package com.xianjin.spm.system.integration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.ValidateResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FlywayMigrationValidationTest {
    private static final String MYSQL_ROOT_URL = System.getenv().getOrDefault(
            "SALES_FLYWAY_ROOT_URL",
            "jdbc:mysql://127.0.0.1:13306/?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=5000&socketTimeout=60000");
    private static final String MYSQL_ROOT_USERNAME = System.getenv().getOrDefault("SALES_FLYWAY_ROOT_USERNAME", "root");
    private static final String MYSQL_ROOT_PASSWORD = System.getenv().getOrDefault("SALES_FLYWAY_ROOT_PASSWORD", "root123456");
    private static final String SCHEMA = "spm_flyway_validate_it";

    @AfterEach
    void tearDown() throws Exception {
        dropSchema();
    }

    @Test
    void migrationsShouldMigrateAndValidateOnEmptyMysqlSchema() throws Exception {
        recreateSchema();
        String schemaUrl = MYSQL_ROOT_URL.replace("/?", "/" + SCHEMA + "?");
        Flyway flyway = Flyway.configure()
                .dataSource(schemaUrl, MYSQL_ROOT_USERNAME, MYSQL_ROOT_PASSWORD)
                .locations("classpath:db/migration")
                .load();

        flyway.migrate();
        ValidateResult result = flyway.validateWithResult();

        assertThat(result.validationSuccessful).isTrue();
        assertThat(tableCount()).isEqualTo(89);
    }

    private void recreateSchema() throws Exception {
        try (Connection connection = DriverManager.getConnection(MYSQL_ROOT_URL, MYSQL_ROOT_USERNAME, MYSQL_ROOT_PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP DATABASE IF EXISTS `" + SCHEMA + "`");
            statement.executeUpdate("CREATE DATABASE `" + SCHEMA + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
        }
    }

    private void dropSchema() throws Exception {
        try (Connection connection = DriverManager.getConnection(MYSQL_ROOT_URL, MYSQL_ROOT_USERNAME, MYSQL_ROOT_PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP DATABASE IF EXISTS `" + SCHEMA + "`");
        }
    }

    private Integer tableCount() throws Exception {
        try (Connection connection = DriverManager.getConnection(
                MYSQL_ROOT_URL.replace("/?", "/" + SCHEMA + "?"),
                MYSQL_ROOT_USERNAME,
                MYSQL_ROOT_PASSWORD);
             Statement statement = connection.createStatement();
             var resultSet = statement.executeQuery("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '" + SCHEMA + "'")) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }
}
