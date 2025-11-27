package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.data.TrainingTypeListResponse;
import com.gym.spring_core.service.TrainingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
@Validated
public class TrainingController {

    private TrainingService trainingService;

    public TrainingController(TrainingService trainingService){
        this.trainingService = trainingService;
    }

    @PostMapping("/trainings")
    public ResponseEntity<?> addTraining(@Valid @RequestBody TrainingData trainingData, AuthContext authContext){
        trainingService.createTraining(trainingData, authContext);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/trainings/types")
    public ResponseEntity<TrainingTypeListResponse> getTrainingTypes(){
        return ResponseEntity.ok(trainingService.getAllTrainingTypes());
    }

}
