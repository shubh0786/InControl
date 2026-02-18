package com.incontrol;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class IncontrolApplication {
    public static void main(String[] args) {
        SpringApplication.run(IncontrolApplication.class, args);
    }
}
