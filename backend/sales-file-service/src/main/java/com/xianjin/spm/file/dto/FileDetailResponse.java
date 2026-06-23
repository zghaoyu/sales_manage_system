package com.xianjin.spm.file.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件详情响应。
 *
 * @param fileId 文件记录 ID
 * @param fileName 文件名称
 * @param fileUrl 文件访问地址
 * @param fileType 文件类型
 * @param fileSize 文件大小（字节）
 * @param storageType 存储类型：1 本地，2 MinIO，3 OSS
 */
@Schema(description = "文件详情响应")
public record FileDetailResponse(
        @Schema(description = "文件记录 ID", example = "1") Long fileId,
        @Schema(description = "文件名称", example = "日报.png") String fileName,
        @Schema(description = "文件访问地址", example = "/files/2026/06/18/xxx.png") String fileUrl,
        @Schema(description = "文件类型", example = "image/png") String fileType,
        @Schema(description = "文件大小，字节", example = "102400") Long fileSize,
        @Schema(description = "存储类型：1 本地，2 MinIO，3 OSS", example = "2") Integer storageType
) {}
