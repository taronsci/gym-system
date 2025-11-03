package com.gym.spring_core;

import com.gym.spring_core.config.ApplicationConfig;
import com.gym.spring_core.facade.GymFacade;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class GymApplication {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(ApplicationConfig.class);

        GymFacade gymFacade = context.getBean(GymFacade.class);

    }
}
