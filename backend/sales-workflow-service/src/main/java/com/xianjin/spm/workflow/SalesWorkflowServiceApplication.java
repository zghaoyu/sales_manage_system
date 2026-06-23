package com.xianjin.spm.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 通用审批流服务启动类。
 *
 * <p>WHY: 扫描根包 {@code com.xianjin.spm}，让 workflow 服务复用 sales-common 中的
 * 统一响应、异常处理和 traceId 过滤器。</p>
 */
@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
public class SalesWorkflowServiceApplication {
    /**
     * 启动 sales-workflow-service。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SalesWorkflowServiceApplication.class, args);
    }
}
