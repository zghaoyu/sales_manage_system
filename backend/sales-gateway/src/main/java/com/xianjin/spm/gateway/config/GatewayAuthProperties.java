package com.xianjin.spm.gateway.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 网关鉴权配置。
 *
 * <p>WHY: 登录、验证码等接口不能要求调用方先登录，所以用配置白名单明确放行范围。</p>
 */
@ConfigurationProperties(prefix = "gateway.auth")
public class GatewayAuthProperties {
    private List<String> whitelist = new ArrayList<>();
    private List<PermissionRule> permissionRules = new ArrayList<>();

    /**
     * 获取无需登录即可访问的路径模式。
     *
     * @return Ant 风格路径白名单
     */
    public List<String> getWhitelist() {
        return whitelist;
    }

    /**
     * 设置无需登录即可访问的路径模式。
     *
     * @param whitelist Ant 风格路径白名单
     */
    public void setWhitelist(List<String> whitelist) {
        this.whitelist = whitelist;
    }

    public List<PermissionRule> getPermissionRules() {
        return permissionRules;
    }

    public void setPermissionRules(List<PermissionRule> permissionRules) {
        this.permissionRules = permissionRules;
    }

    public static class PermissionRule {
        private String method;
        private String path;
        private String permissionCode;

        public String getMethod() {
            return method;
        }

        public void setMethod(String method) {
            this.method = method;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public String getPermissionCode() {
            return permissionCode;
        }

        public void setPermissionCode(String permissionCode) {
            this.permissionCode = permissionCode;
        }
    }
}
