package com.xianjin.spm.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI智能分析服务启动类。
 *
 * <p>WHY: 扫描根包 {@code com.xianjin.spm}，让 AI 服务复用公共响应、
 * 全局异常处理和 traceId 过滤器；本轮只做 mock Agent 骨架，不接真实大模型。</p>
 */
@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
public class SalesAiServiceApplication {
    /**
     * 启动 sales-ai-service。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SalesAiServiceApplication.class, args);
    }
}
