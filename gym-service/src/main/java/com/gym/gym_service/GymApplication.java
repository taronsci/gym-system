package com.gym.gym_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class GymApplication extends SpringBootServletInitializer {
    public static void main(String[] args) {
        SpringApplication.run(GymApplication.class, args);
    }
}
