package com.xianjin.spm.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * 系统参数配置实体，对应 sys_config 表。
 */
@TableName("sys_config")
public class SysConfig extends BaseEntity {
    private String configKey;
    private String configValue;
    private String configDesc;
    private Integer configStatus;

    public String getConfigKey() { return configKey; }
    public void setConfigKey(String configKey) { this.configKey = configKey; }
    public String getConfigValue() { return configValue; }
    public void setConfigValue(String configValue) { this.configValue = configValue; }
    public String getConfigDesc() { return configDesc; }
    public void setConfigDesc(String configDesc) { this.configDesc = configDesc; }
    public Integer getConfigStatus() { return configStatus; }
    public void setConfigStatus(Integer configStatus) { this.configStatus = configStatus; }
}
