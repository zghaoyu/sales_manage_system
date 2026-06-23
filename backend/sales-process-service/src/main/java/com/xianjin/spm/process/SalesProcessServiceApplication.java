package com.xianjin.spm.process;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
public class SalesProcessServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SalesProcessServiceApplication.class, args);
    }
}
