package com.xianjin.spm.file.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * 系统文件实体，对应 sys_file 表。
 */
@TableName("sys_file")
public class SysFile extends BaseEntity {
    private String fileName;
    private String fileUrl;
    private String fileType;
    private Long fileSize;
    private Integer storageType;
    private Long uploadUserId;

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public Integer getStorageType() { return storageType; }
    public void setStorageType(Integer storageType) { this.storageType = storageType; }
    public Long getUploadUserId() { return uploadUserId; }
    public void setUploadUserId(Long uploadUserId) { this.uploadUserId = uploadUserId; }
}
