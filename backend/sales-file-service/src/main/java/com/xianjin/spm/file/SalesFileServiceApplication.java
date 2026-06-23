package com.xianjin.spm.file;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
public class SalesFileServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SalesFileServiceApplication.class, args);
    }
}
