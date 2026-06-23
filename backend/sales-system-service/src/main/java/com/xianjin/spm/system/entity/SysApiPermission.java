package com.xianjin.spm.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * 接口权限实体，对应 sys_api_permission 表。
 */
@TableName("sys_api_permission")
public class SysApiPermission extends BaseEntity {
    private String apiCode;
    private String apiName;
    private String httpMethod;
    private String apiPath;
    private String permissionCode;
    private Integer apiStatus;

    public String getApiCode() { return apiCode; }
    public void setApiCode(String apiCode) { this.apiCode = apiCode; }
    public String getApiName() { return apiName; }
    public void setApiName(String apiName) { this.apiName = apiName; }
    public String getHttpMethod() { return httpMethod; }
    public void setHttpMethod(String httpMethod) { this.httpMethod = httpMethod; }
    public String getApiPath() { return apiPath; }
    public void setApiPath(String apiPath) { this.apiPath = apiPath; }
    public String getPermissionCode() { return permissionCode; }
    public void setPermissionCode(String permissionCode) { this.permissionCode = permissionCode; }
    public Integer getApiStatus() { return apiStatus; }
    public void setApiStatus(Integer apiStatus) { this.apiStatus = apiStatus; }
}
