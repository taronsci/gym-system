package com.gym.spring_core.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan(basePackages = "com.gym.spring_core")
@PropertySource("classpath:application.properties")
public class ApplicationConfig {

}
