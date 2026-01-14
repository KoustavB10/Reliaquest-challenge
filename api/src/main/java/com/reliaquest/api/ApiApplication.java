package com.reliaquest.api;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication(scanBasePackages = {"com.reliaquest.api"})
public class ApiApplication {

    public static void main(String[] args) {
        log.info("Reliaquest Api Application Started");
        SpringApplication.run(ApiApplication.class, args);
    }
}
