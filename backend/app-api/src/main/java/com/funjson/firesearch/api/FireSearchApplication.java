package com.funjson.firesearch.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.funjson.firesearch")
public class FireSearchApplication {
    public static void main(String[] args) {
        SpringApplication.run(FireSearchApplication.class, args);
    }
}
