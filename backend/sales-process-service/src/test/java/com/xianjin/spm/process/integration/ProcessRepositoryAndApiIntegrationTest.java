package com.xianjin.spm.process.integration;

import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.process.dto.WorkPlanSaveRequest;
import com.xianjin.spm.process.repository.ProcessRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "knife4j.enable=false",
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false"
})
class ProcessRepositoryAndApiIntegrationTest {
    private static final String PLAN_NO = "IT-WP-010";

    @LocalServerPort
    private int port;

    @Autowired
    private ProcessRepository processRepository;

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
    void repositoryShouldWriteAndReadWorkPlanWithMysqlDataPermission() {
        Long id = processRepository.saveWorkPlan(new WorkPlanSaveRequest(
                null, PLAN_NO, 6L, "SD001", 10L, 100L, LocalDate.of(2026, 6, 19),
                "VISIT", "integration work plan", 1));

        assertThat(id).isPositive();
        assertThat(processRepository.findWorkPlansByScope(DataPermission.self(6L)))
                .anySatisfy(plan -> {
                    assertThat(plan.id()).isEqualTo(id);
                    assertThat(plan.planNo()).isEqualTo(PLAN_NO);
                    assertThat(plan.planStatus()).isEqualTo("PENDING");
                });
        assertThat(processRepository.findWorkPlansByScope(DataPermission.self(5L)))
                .noneMatch(plan -> PLAN_NO.equals(plan.planNo()));
        assertThat(processRepository.findWorkPlansByScope(
                new DataPermission(5L, com.xianjin.spm.common.DataScope.OFFICE, 10L, 100L, java.util.List.of())))
                .anyMatch(plan -> PLAN_NO.equals(plan.planNo()));
    }

    @Test
    void restAssuredShouldCreateAndQueryWorkPlanThroughHttp() {
        Integer id = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "planNo", PLAN_NO,
                        "userId", 6,
                        "employeeNo", "SD001",
                        "divisionId", 10,
                        "officeId", 100,
                        "planDate", "2026-06-19",
                        "workType", "VISIT",
                        "planContent", "integration work plan",
                        "planStatus", 1
                ))
                .when()
                .post("/api/v1/work-plan/save")
                .then()
                .statusCode(200)
                .body("code", equalTo(0))
                .body("data.id", notNullValue())
                .extract()
                .path("data.id");

        RestAssured.given()
                .header("X-User-Id", "6")
                .header("X-Data-Scope", "SELF")
                .when()
                .get("/api/v1/work-plan/my-list")
                .then()
                .statusCode(200)
                .body("code", equalTo(0))
                .body("data.id", hasItem(id))
                .body("data.planNo", hasItem(PLAN_NO));
    }

    private void cleanup() {
        jdbcClient.sql("delete from work_plan where plan_no = :planNo")
                .param("planNo", PLAN_NO)
                .update();
    }
}
