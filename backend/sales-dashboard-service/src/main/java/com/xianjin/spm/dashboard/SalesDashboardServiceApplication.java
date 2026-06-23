package com.xianjin.spm.dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
public class SalesDashboardServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SalesDashboardServiceApplication.class, args);
    }
}
