package com.xianjin.spm.message;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
public class SalesMessageServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SalesMessageServiceApplication.class, args);
    }
}
