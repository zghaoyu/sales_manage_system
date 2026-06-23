package com.xianjin.spm.file.controller;

import com.xianjin.spm.file.dto.FileDetailResponse;
import com.xianjin.spm.file.dto.FileUploadResponse;
import com.xianjin.spm.file.service.FileService;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * FileController MockMvc 契约测试，锁定上传/详情接口的路径、响应结构和用户头解析。
 */
class FileControllerTest {
    private final FileService fileService = mock(FileService.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new FileController(fileService)).build();

    @Test
    void uploadShouldReturnApiResponseAndPassUserId() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "daily.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));
        when(fileService.upload(any(), eq(6L)))
                .thenReturn(new FileUploadResponse(10L, "daily.txt", 5L, "/sales-platform/daily.txt", 2));

        mockMvc.perform(multipart("/api/v1/file/upload")
                        .file(file)
                        .header("X-User-Id", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.fileId").value(10))
                .andExpect(jsonPath("$.data.fileName").value("daily.txt"))
                .andExpect(jsonPath("$.data.fileUrl").value("/sales-platform/daily.txt"));

        verify(fileService).upload(any(), eq(6L));
    }

    @Test
    void uploadShouldFallbackUserIdToZeroWhenHeaderInvalid() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "daily.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));
        when(fileService.upload(any(), eq(0L)))
                .thenReturn(new FileUploadResponse(11L, "daily.txt", 5L, "/sales-platform/daily.txt", 2));

        mockMvc.perform(multipart("/api/v1/file/upload")
                        .file(file)
                        .header("X-User-Id", "bad-user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fileId").value(11));

        verify(fileService).upload(any(), eq(0L));
    }

    @Test
    void detailShouldReturnApiResponse() throws Exception {
        when(fileService.detail(10L))
                .thenReturn(new FileDetailResponse(10L, "daily.txt", "/sales-platform/daily.txt", "text/plain", 5L, 2));

        mockMvc.perform(get("/api/v1/file/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.fileId").value(10))
                .andExpect(jsonPath("$.data.fileType").value("text/plain"));

        verify(fileService).detail(10L);
    }

    @Test
    void deleteShouldReturnSuccess() throws Exception {
        when(fileService.delete(10L)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/file/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(fileService).delete(10L);
    }
}
