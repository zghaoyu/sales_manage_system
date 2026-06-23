package com.xianjin.spm.evaluation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.xianjin.spm")
public class SalesEvaluationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SalesEvaluationServiceApplication.class, args);
    }
}
