package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.service.PptGenerationService;
import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PptGenerationControllerTest {
    private final PptGenerationService pptGenerationService = mock(PptGenerationService.class);
    private final PptGenerationController controller = new PptGenerationController(pptGenerationService);

    @Test
    void createShouldPassPermissionContext() {
        PptGenerationController.PptCreateRequest request = new PptGenerationController.PptCreateRequest(
                "CHAIRMAN", "202606", 4, 0L, "董事长简报", "CHAIRMAN_STD");
        DataPermission permission = DataPermission.self(6L);
        when(pptGenerationService.create("t1", "CHAIRMAN", "202606", 4, 0L,
                "董事长简报", "CHAIRMAN_STD", permission))
                .thenReturn(Map.of("id", 1L, "file_url", "/mock-files/ppt/1.pptx"));

        ApiResponse<Map<String, Object>> response = controller.create(
                request, "t1", "6", null, null, null, null);

        assertThat(response.data()).containsEntry("id", 1L);
        verify(pptGenerationService).create("t1", "CHAIRMAN", "202606", 4, 0L,
                "董事长简报", "CHAIRMAN_STD", permission);
    }

    @Test
    void listShouldReturnApiResponse() {
        when(pptGenerationService.list("CHAIRMAN")).thenReturn(List.of(Map.of("id", 1L)));

        ApiResponse<List<Map<String, Object>>> response = controller.list("CHAIRMAN");

        assertThat(response.data()).hasSize(1);
    }

    @Test
    void previewAndDownloadShouldReturnMockMarkedUrls() {
        when(pptGenerationService.preview(1L)).thenReturn(Map.of("mock", true, "previewUrl", "/mock"));
        when(pptGenerationService.download(1L)).thenReturn(Map.of("mock", true, "downloadUrl", "/mock"));

        assertThat(controller.preview(1L).data()).containsEntry("mock", true);
        assertThat(controller.download(1L).data()).containsEntry("mock", true);
    }
}
