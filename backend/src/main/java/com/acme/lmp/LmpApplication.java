package com.acme.lmp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LmpApplication {
    public static void main(String[] args) {
        SpringApplication.run(LmpApplication.class, args);
    }
}
