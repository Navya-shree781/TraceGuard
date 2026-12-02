package com.traceguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TraceguardBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(TraceguardBackendApplication.class, args);
    }
}
