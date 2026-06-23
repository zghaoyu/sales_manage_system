package com.xianjin.spm.file.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.file.dto.FileDetailResponse;
import com.xianjin.spm.file.dto.FileUploadResponse;
import com.xianjin.spm.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传、文件详情接口。
 *
 * <p>边界: P1 接入 MinIO 并落 sys_file；删除、批量上传放后续轮次。</p>
 */
@Tag(name = "文件中心", description = "文件上传、文件详情接口")
@Validated
@RestController
@RequestMapping("/api/v1/file")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    /**
     * 上传文件。
     *
     * @param file 上传文件
     * @param userId gateway 透传的上传人用户 ID
     * @return 上传响应
     */
    @Operation(summary = "上传文件", description = "上传文件到 MinIO 并落 sys_file，返回 fileId 与访问地址")
    @PostMapping("/upload")
    public ApiResponse<FileUploadResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(fileService.upload(file, parseUserId(userId)));
    }

    /**
     * 查询文件详情。
     *
     * @param id 文件 ID
     * @return 文件详情
     */
    @Operation(summary = "查询文件详情", description = "按文件 ID 查询 sys_file 记录")
    @GetMapping("/{id}")
    public ApiResponse<FileDetailResponse> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(fileService.detail(id));
    }

    @Operation(summary = "删除文件", description = "按文件 ID 逻辑删除 sys_file 记录")
    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Boolean>> delete(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", fileService.delete(id)));
    }

    private Long parseUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            return 0L;
        }
        try {
            return Long.valueOf(userId.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }
}
