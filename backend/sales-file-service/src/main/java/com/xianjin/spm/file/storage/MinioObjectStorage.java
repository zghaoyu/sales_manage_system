package com.xianjin.spm.file.storage;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import jakarta.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.net.URLConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 基于 MinIO 的对象存储实现。
 *
 * <p>WHY: 启动时确保 bucket 存在；上传用 contentType 兜底推导。fileUrl 返回相对路径
 * /{bucket}/{objectKey}，由网关/Nginx 或预签名 URL 转换为可访问地址。</p>
 */
@Component
public class MinioObjectStorage implements ObjectStorage {
    private static final Logger log = LoggerFactory.getLogger(MinioObjectStorage.class);

    private final MinioClient minioClient;
    private final String bucket;

    public MinioObjectStorage(MinioClient minioClient,
                              @Value("${minio.bucket:sales-platform}") String bucket) {
        this.minioClient = minioClient;
        this.bucket = bucket;
    }

    /**
     * 启动后确保 bucket 存在。
     */
    @PostConstruct
    public void ensureBucket() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("minio bucket created: {}", bucket);
            }
        } catch (Exception e) {
            // 边界: 启动时 MinIO 未就绪不阻断服务启动，上传时再失败。
            log.warn("minio bucket check failed: {}", e.getMessage());
        }
    }

    @Override
    public String upload(String objectKey, String fileName, byte[] bytes) {
        String contentType = guessContentType(fileName);
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .contentType(contentType)
                    .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                    .build());
        } catch (Exception e) {
            throw new IllegalStateException("minio upload failed", e);
        }
        return "/" + bucket + "/" + objectKey;
    }

    private String guessContentType(String fileName) {
        String type = URLConnection.guessContentTypeFromName(fileName);
        return type == null ? "application/octet-stream" : type;
    }
}
