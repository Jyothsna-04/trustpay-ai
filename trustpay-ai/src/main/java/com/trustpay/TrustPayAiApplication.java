package com.trustpay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TrustPayAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrustPayAiApplication.class, args);
    }
}
