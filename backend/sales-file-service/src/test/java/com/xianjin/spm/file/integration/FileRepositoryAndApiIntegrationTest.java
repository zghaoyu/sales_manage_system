package com.xianjin.spm.file.integration;

import com.xianjin.spm.file.entity.SysFile;
import com.xianjin.spm.file.repository.FileRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "knife4j.enable=false",
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false"
})
class FileRepositoryAndApiIntegrationTest {
    private static final String FILE_NAME = "it-file-010.txt";

    @LocalServerPort
    private int port;

    @Autowired
    private FileRepository fileRepository;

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
    void repositoryShouldWriteQueryAndDeleteFileWithMysql() {
        SysFile file = new SysFile();
        file.setFileName(FILE_NAME);
        file.setFileUrl("/files/it-file-010.txt");
        file.setFileType("text/plain");
        file.setFileSize(12L);
        file.setStorageType(2);
        file.setUploadUserId(6L);

        fileRepository.save(file);

        assertThat(file.getId()).isPositive();
        assertThat(fileRepository.findById(file.getId()))
                .hasValueSatisfying(detail -> {
                    assertThat(detail.fileName()).isEqualTo(FILE_NAME);
                    assertThat(detail.fileType()).isEqualTo("text/plain");
                    assertThat(detail.storageType()).isEqualTo(2);
                });
        assertThat(fileRepository.deleteById(file.getId())).isTrue();
        assertThat(fileRepository.findById(file.getId())).isEmpty();
    }

    @Test
    void restAssuredShouldRejectDisallowedUploadType() {
        RestAssured.given()
                .multiPart("file", "blocked.exe", "bad".getBytes(), "application/x-msdownload")
                .header("X-User-Id", "6")
                .when()
                .post("/api/v1/file/upload")
                .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("code", equalTo(400))
                .body("message", equalTo("file type not allowed"));
    }

    private void cleanup() {
        jdbcClient.sql("delete from sys_file where file_name = :fileName")
                .param("fileName", FILE_NAME)
                .update();
    }
}
