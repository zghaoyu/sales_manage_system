package com.xianjin.spm.file.storage;

/**
 * 对象存储抽象，隔离 MinIO 实现与上传逻辑，便于单测 mock 与替换为 OSS。
 */
public interface ObjectStorage {

    /**
     * 上传文件到对象存储并返回可访问的相对地址。
     *
     * @param objectKey 对象 key（如 2026/06/18/uuid.png）
     * @param fileName 原始文件名，用于推导 contentType
     * @param bytes 文件内容
     * @return 文件访问地址（相对路径或可访问 URL）
     */
    String upload(String objectKey, String fileName, byte[] bytes);
}
