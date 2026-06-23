package com.xianjin.spm.auth;

import com.xianjin.spm.auth.config.FeishuAuthProperties;
import com.xianjin.spm.auth.config.SfaAuthProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 认证服务启动类。
 *
 * <p>WHY: scanBasePackages 覆盖 {@code com.xianjin.spm}，让 auth 服务能扫描到
 * sales-common 中的统一异常处理和 traceId 过滤器。</p>
 */
@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
@EnableConfigurationProperties({FeishuAuthProperties.class, SfaAuthProperties.class})
public class SalesAuthServiceApplication {
    /**
     * 启动 sales-auth-service。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SalesAuthServiceApplication.class, args);
    }
}
