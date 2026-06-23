package com.xianjin.spm.org.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xianjin.spm.org.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;

/**
 * 组织部门表 Mapper，部门树通过 BaseMapper 全量查询后在应用层组装。
 */
@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {
}
