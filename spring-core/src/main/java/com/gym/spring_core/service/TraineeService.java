package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import org.springframework.stereotype.Service;

@Service
public class TraineeService {

    private TraineeDAO traineeDAO;

    public TraineeService(TraineeDAO traineeDAO){
        this.traineeDAO = traineeDAO;
    }
}
