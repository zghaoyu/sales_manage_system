package com.xianjin.spm.system.integration;

import com.xianjin.spm.system.dto.ApiPermissionSaveRequest;
import com.xianjin.spm.system.repository.SystemRepository;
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
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.flyway.enabled=false",
        "knife4j.enable=false",
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false"
})
class SystemRepositoryAndApiIntegrationTest {
    private static final String API_CODE = "IT_SYSTEM_PERMISSION";
    private static final String API_PATH = "/api/v1/it/system-permission";

    @LocalServerPort
    private int port;

    @Autowired
    private SystemRepository systemRepository;

    @Autowired
    private JdbcClient jdbcClient;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        cleanup();
    }

    @AfterEach
    void tearDown() {
        cleanup();
        RestAssured.reset();
    }

    @Test
    void repositoryShouldWriteAndQueryApiPermissionWithMysql() {
        Long id = systemRepository.saveApiPermission(new ApiPermissionSaveRequest(
                null, API_CODE, "集成测试接口", "GET", API_PATH, "api:it:system-permission", 1));

        assertThat(id).isPositive();
        assertThat(systemRepository.findApiPermissions("IT_SYSTEM"))
                .anySatisfy(permission -> {
                    assertThat(permission.id()).isEqualTo(id);
                    assertThat(permission.apiCode()).isEqualTo(API_CODE);
                    assertThat(permission.apiPath()).isEqualTo(API_PATH);
                });
    }

    @Test
    void restAssuredShouldSaveAndQueryApiPermissionThroughHttp() {
        Integer id = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "apiCode", API_CODE,
                        "apiName", "集成测试接口",
                        "httpMethod", "GET",
                        "apiPath", API_PATH,
                        "permissionCode", "api:it:system-permission",
                        "apiStatus", 1
                ))
                .when()
                .post("/api/v1/api-permission/save")
                .then()
                .statusCode(200)
                .body("code", equalTo(0))
                .body("data.id", notNullValue())
                .extract()
                .path("data.id");

        RestAssured.given()
                .queryParam("keyword", "IT_SYSTEM")
                .when()
                .get("/api/v1/api-permission/list")
                .then()
                .statusCode(200)
                .body("code", equalTo(0))
                .body("data.id", hasItem(id))
                .body("data.apiCode", hasItem(API_CODE));
    }

    private void cleanup() {
        jdbcClient.sql("delete from sys_api_permission where api_code = :apiCode")
                .param("apiCode", API_CODE)
                .update();
    }
}
