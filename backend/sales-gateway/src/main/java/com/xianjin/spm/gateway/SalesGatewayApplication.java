package com.xianjin.spm.gateway;

import com.xianjin.spm.gateway.config.GatewayAuthProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * API 网关启动类。
 *
 * <p>WHY: PC Web 和后续移动端都应先访问 gateway，再由 gateway 统一做鉴权和路由。</p>
 */
@SpringBootApplication
@EnableConfigurationProperties(GatewayAuthProperties.class)
public class SalesGatewayApplication {
    /**
     * 启动 sales-gateway。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SalesGatewayApplication.class, args);
    }
}
