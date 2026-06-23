package com.xianjin.spm.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * 字典类型实体，对应 sys_dict_type 表。
 */
@TableName("sys_dict_type")
public class SysDictType extends BaseEntity {
    private String dictCode;
    private String dictName;
    private Integer dictStatus;

    public String getDictCode() { return dictCode; }
    public void setDictCode(String dictCode) { this.dictCode = dictCode; }
    public String getDictName() { return dictName; }
    public void setDictName(String dictName) { this.dictName = dictName; }
    public Integer getDictStatus() { return dictStatus; }
    public void setDictStatus(Integer dictStatus) { this.dictStatus = dictStatus; }
}
