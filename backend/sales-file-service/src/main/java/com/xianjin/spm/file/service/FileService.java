package com.xianjin.spm.file.service;

import com.xianjin.spm.common.AuditLog;
import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.OperationLog;
import com.xianjin.spm.file.dto.FileDetailResponse;
import com.xianjin.spm.file.dto.FileUploadResponse;
import com.xianjin.spm.file.entity.SysFile;
import com.xianjin.spm.file.repository.FileRepository;
import com.xianjin.spm.file.storage.ObjectStorage;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务应用层。
 *
 * <p>WHY: 组合对象存储上传与 sys_file 落库；objectKey 按日期分目录 + UUID，避免同名覆盖。
 * 上传失败抛业务异常，不向调用方暴露存储实现细节。</p>
 */
@Service
public class FileService {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "application/pdf",
            "text/plain");

    private final ObjectStorage objectStorage;
    private final FileRepository fileRepository;

    public FileService(ObjectStorage objectStorage, FileRepository fileRepository) {
        this.objectStorage = objectStorage;
        this.fileRepository = fileRepository;
    }

    /**
     * 上传文件并落库。
     *
     * @param file 上传文件
     * @param uploadUserId 上传人用户 ID
     * @return 上传响应
     */
    @OperationLog(moduleName = "file", operationType = 1, bizType = 40, content = "upload file")
    public FileUploadResponse upload(MultipartFile file, Long uploadUserId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "file is empty");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(400, "file size exceeds limit");
        }
        String contentType = normalizeContentType(file.getContentType());
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BusinessException(400, "file type not allowed");
        }
        String originalName = sanitizeFileName(file.getOriginalFilename());
        String objectKey = buildObjectKey(originalName);
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new BusinessException(400, "file read failed");
        }
        String fileUrl;
        try {
            fileUrl = objectStorage.upload(objectKey, originalName, bytes);
        } catch (RuntimeException e) {
            throw new BusinessException(500, "file storage failed");
        }

        SysFile sysFile = new SysFile();
        sysFile.setFileName(originalName);
        sysFile.setFileUrl(fileUrl);
        sysFile.setFileType(contentType);
        sysFile.setFileSize(file.getSize());
        sysFile.setStorageType(2);
        sysFile.setUploadUserId(uploadUserId == null ? 0L : uploadUserId);
        fileRepository.save(sysFile);

        return new FileUploadResponse(
                sysFile.getId(), sysFile.getFileName(), sysFile.getFileSize(), sysFile.getFileUrl(), sysFile.getStorageType());
    }

    /**
     * 查询文件详情。
     *
     * @param fileId 文件 ID
     * @return 文件详情
     * @throws BusinessException 文件不存在
     */
    public FileDetailResponse detail(Long fileId) {
        return fileRepository.findById(fileId)
                .orElseThrow(() -> new BusinessException(404, "file not found"));
    }

    @OperationLog(moduleName = "file", operationType = 3, bizType = 40, content = "delete file")
    @AuditLog(auditType = 4, bizType = 40)
    public boolean delete(Long fileId) {
        if (fileId == null || fileId <= 0) {
            throw new BusinessException(400, "fileId is required");
        }
        return fileRepository.deleteById(fileId);
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return "application/octet-stream";
        }
        return contentType.trim().toLowerCase(Locale.ROOT);
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "unknown";
        }
        String simpleName = Paths.get(fileName).getFileName().toString();
        String sanitized = simpleName.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
        return sanitized.isBlank() ? "unknown" : sanitized;
    }

    private String buildObjectKey(String fileName) {
        String datePath = LocalDate.now().format(DATE_FMT);
        String ext = "";
        int dot = fileName.lastIndexOf('.');
        if (dot >= 0 && dot < fileName.length() - 1) {
            ext = fileName.substring(dot);
        }
        return datePath + "/" + UUID.randomUUID().toString().replace("-", "") + ext;
    }
}
