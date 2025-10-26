package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainerDAO;
import org.springframework.stereotype.Service;

@Service
public class TrainerService {
    private TrainerDAO trainerDAO;

    public TrainerService(TrainerDAO trainerDAO){
        this.trainerDAO = trainerDAO;
    }
}
