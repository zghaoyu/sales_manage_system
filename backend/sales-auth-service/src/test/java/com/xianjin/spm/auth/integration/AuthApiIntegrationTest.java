package com.xianjin.spm.auth.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "auth.jwt-secret=integration-test-jwt-secret",
        "knife4j.enable=false",
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false"
})
class AuthApiIntegrationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private JdbcClient jdbcClient;

    private long maxLoginLogId;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        maxLoginLogId = maxId("sys_login_log");
    }

    @AfterEach
    void tearDown() {
        jdbcClient.sql("delete from sys_login_log where id > :id")
                .param("id", maxLoginLogId)
                .update();
        RestAssured.reset();
    }

    @Test
    void feishuLoginShouldIssueJwtAndRecordLoginLog() {
        String accessToken = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("code", "emp:SD001"))
                .when()
                .post("/api/v1/auth/feishu/login")
                .then()
                .statusCode(200)
                .body("code", equalTo(0))
                .body("data.accessToken", notNullValue())
                .body("data.refreshToken", notNullValue())
                .body("data.currentUser.id", equalTo(6))
                .extract()
                .path("data.accessToken");

        RestAssured.given()
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .get("/api/v1/auth/current-user")
                .then()
                .statusCode(200)
                .body("code", equalTo(0))
                .body("data.id", equalTo(6))
                .body("data.employeeNo", equalTo("SD001"));

        Long loginLogCount = jdbcClient.sql("""
                        select count(*)
                        from sys_login_log
                        where id > :id and user_id = 6 and employee_no = 'SD001' and login_status = 1
                        """)
                .param("id", maxLoginLogId)
                .query(Long.class)
                .single();
        assertThat(loginLogCount).isGreaterThan(0);
    }

    private long maxId(String tableName) {
        return jdbcClient.sql("select coalesce(max(id), 0) from " + tableName)
                .query(Long.class)
                .single();
    }
}
