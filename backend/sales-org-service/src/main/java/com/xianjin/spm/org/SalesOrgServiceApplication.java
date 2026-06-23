package com.xianjin.spm.org;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 组织服务启动类。
 *
 * <p>WHY: 组织服务复用 sales-common 的统一响应、异常和 traceId 能力，所以扫描根包
 * {@code com.xianjin.spm}。</p>
 */
@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
public class SalesOrgServiceApplication {
    /**
     * 启动 sales-org-service。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SalesOrgServiceApplication.class, args);
    }
}
