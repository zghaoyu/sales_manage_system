package com.xianjin.spm.file.repository;

import com.xianjin.spm.file.dto.FileDetailResponse;
import com.xianjin.spm.file.entity.SysFile;
import com.xianjin.spm.file.mapper.SysFileMapper;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * 文件记录数据访问层，负责 sys_file 落库与查询。
 */
@Repository
public class FileRepository {
    private final SysFileMapper sysFileMapper;

    public FileRepository(SysFileMapper sysFileMapper) {
        this.sysFileMapper = sysFileMapper;
    }

    /**
     * 落库文件记录。
     *
     * @param sysFile 文件实体
     * @return 带 ID 的文件实体
     */
    public SysFile save(SysFile sysFile) {
        sysFileMapper.insert(sysFile);
        return sysFile;
    }

    /**
     * 按文件 ID 查询文件详情。
     *
     * @param fileId 文件 ID
     * @return 文件详情；不存在或已删除时为空
     */
    public Optional<FileDetailResponse> findById(Long fileId) {
        SysFile file = sysFileMapper.selectById(fileId);
        return Optional.ofNullable(file).map(this::toDetail);
    }

    public boolean deleteById(Long fileId) {
        return sysFileMapper.deleteById(fileId) > 0;
    }

    private FileDetailResponse toDetail(SysFile f) {
        return new FileDetailResponse(
                f.getId(), f.getFileName(), f.getFileUrl(), f.getFileType(), f.getFileSize(), f.getStorageType());
    }
}
