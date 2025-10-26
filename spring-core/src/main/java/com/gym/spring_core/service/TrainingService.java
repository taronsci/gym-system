package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainingDAO;
import org.springframework.stereotype.Service;

@Service
public class TrainingService {
    private TrainingDAO trainingDAO;

    public TrainingService(TrainingDAO trainingDAO){
        this.trainingDAO = trainingDAO;
    }
}
