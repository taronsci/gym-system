package com.gym.spring_core;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.config.ApplicationConfig;

import com.gym.spring_core.data.TrainerData;
import com.gym.spring_core.data.UserData;
import com.gym.spring_core.model.Specialization;
import com.gym.spring_core.service.TraineeService;
import com.gym.spring_core.service.TrainerService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;


public class GymApplication {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(ApplicationConfig.class);
    }
}
