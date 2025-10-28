package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainingDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TrainingService {
    private TrainingDAO trainingDAO;

    @Autowired
    public TrainingService(TrainingDAO trainingDAO){
        this.trainingDAO = trainingDAO;
    }

    public void createTraining(){

    }
}
