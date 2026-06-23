package com.xianjin.spm.file.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.file.dto.FileDetailResponse;
import com.xianjin.spm.file.dto.FileUploadResponse;
import com.xianjin.spm.file.entity.SysFile;
import com.xianjin.spm.file.repository.FileRepository;
import com.xianjin.spm.file.storage.ObjectStorage;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 文件服务单元测试，锁定上传校验、存储异常转换和详情查询契约。
 */
class FileServiceTest {
    private final ObjectStorage objectStorage = mock(ObjectStorage.class);
    private final FileRepository fileRepository = mock(FileRepository.class);
    private final FileService fileService = new FileService(objectStorage, fileRepository);

    @Test
    void uploadShouldStoreObjectAndSaveFileRecord() {
        MockMultipartFile file = textFile("../daily:report?.txt", "hello");
        when(objectStorage.upload(anyString(), eq("daily_report_.txt"), any()))
                .thenReturn("/sales-platform/2026/06/19/demo.txt");
        doAnswer(invocation -> {
            SysFile sysFile = invocation.getArgument(0);
            sysFile.setId(11L);
            return sysFile;
        }).when(fileRepository).save(any(SysFile.class));

        FileUploadResponse response = fileService.upload(file, 6L);

        assertThat(response.fileId()).isEqualTo(11L);
        assertThat(response.fileName()).isEqualTo("daily_report_.txt");
        assertThat(response.fileSize()).isEqualTo(5L);
        assertThat(response.fileUrl()).isEqualTo("/sales-platform/2026/06/19/demo.txt");
        assertThat(response.storageType()).isEqualTo(2);
        verify(objectStorage).upload(anyString(), eq("daily_report_.txt"), eq("hello".getBytes(StandardCharsets.UTF_8)));
        verify(fileRepository).save(any(SysFile.class));
    }

    @Test
    void uploadShouldRejectEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "empty.txt", "text/plain", new byte[0]);

        assertThatThrownBy(() -> fileService.upload(file, 6L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("file is empty");

        verify(objectStorage, never()).upload(anyString(), anyString(), any());
        verify(fileRepository, never()).save(any(SysFile.class));
    }

    @Test
    void uploadShouldRejectOversizeFile() {
        byte[] bytes = new byte[10 * 1024 * 1024 + 1];
        MockMultipartFile file = new MockMultipartFile("file", "big.txt", "text/plain", bytes);

        assertThatThrownBy(() -> fileService.upload(file, 6L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("file size exceeds limit");

        verify(objectStorage, never()).upload(anyString(), anyString(), any());
    }

    @Test
    void uploadShouldRejectUnsupportedType() {
        MockMultipartFile file = new MockMultipartFile("file", "run.sh", "application/x-sh", "rm".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> fileService.upload(file, 6L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("file type not allowed");

        verify(objectStorage, never()).upload(anyString(), anyString(), any());
    }

    @Test
    void uploadShouldConvertStorageException() {
        MockMultipartFile file = textFile("daily.txt", "hello");
        when(objectStorage.upload(anyString(), eq("daily.txt"), any()))
                .thenThrow(new IllegalStateException("minio upload failed"));

        assertThatThrownBy(() -> fileService.upload(file, 6L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("file storage failed");

        verify(fileRepository, never()).save(any(SysFile.class));
    }

    @Test
    void detailShouldReturnRepositoryResult() {
        FileDetailResponse detail = new FileDetailResponse(1L, "a.txt", "/sales-platform/a.txt", "text/plain", 1L, 2);
        when(fileRepository.findById(1L)).thenReturn(Optional.of(detail));

        assertThat(fileService.detail(1L)).isSameAs(detail);
        verify(fileRepository).findById(1L);
    }

    @Test
    void detailShouldThrowWhenMissing() {
        when(fileRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fileService.detail(99L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("file not found");
    }

    @Test
    void deleteShouldRejectInvalidId() {
        assertThatThrownBy(() -> fileService.delete(0L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("fileId is required");
    }

    @Test
    void deleteShouldDelegateToRepository() {
        when(fileRepository.deleteById(10L)).thenReturn(true);

        assertThat(fileService.delete(10L)).isTrue();
        verify(fileRepository).deleteById(10L);
    }

    private MockMultipartFile textFile(String fileName, String content) {
        return new MockMultipartFile("file", fileName, "text/plain", content.getBytes(StandardCharsets.UTF_8));
    }
}
