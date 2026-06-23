package com.xianjin.spm.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
public class SalesSystemServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SalesSystemServiceApplication.class, args);
    }
}
