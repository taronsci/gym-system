package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.*;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.service.TrainerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class TrainerController {

    private TrainerService trainerService;

    public TrainerController(TrainerService trainerService){
        this.trainerService = trainerService;
    }

    @PostMapping("/trainers")
    public ResponseEntity<AuthContext> registerTrainee(@Valid @RequestBody TrainerData trainerData){
        Trainer tr = trainerService.createTrainer(trainerData);

        AuthContext authContext = new AuthContext(tr.getUsername(), tr.getPassword());
        return ResponseEntity.ok(authContext);
    }

    @GetMapping("/trainers/{username}")
    @RequiresAuth
    public ResponseEntity<TrainerProfileResponse> getTrainerProfile(@PathVariable String username,
                                                                    AuthContext authContext) {
        TrainerProfileResponse response = trainerService.getTrainerProfile(username, authContext);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/trainers/{username}")
    @RequiresAuth
    public ResponseEntity<?> activateTrainer(@PathVariable String username,
                                             @RequestBody boolean isActive,
                                             AuthContext authContext) {
        if (trainerService.setActive(username, isActive, authContext))
            return ResponseEntity.ok().build();
        else
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @PutMapping("/trainers/{username}")
    @RequiresAuth
    public ResponseEntity<TrainerProfileResponse> updateTrainerProfile(@PathVariable String username,
                                                                       @Valid @RequestBody TrainerData trainerData,
                                                                       AuthContext authContext){
        TrainerProfileResponse tpr = trainerService.updateTrainer(username, trainerData, authContext);
        return ResponseEntity.ok(tpr);
    }

    @GetMapping("/trainers/trainings")
    @RequiresAuth
    public ResponseEntity<TrainingListResponse> getTrainerTrainingsList(@Valid @RequestBody TrainingListRequest trainingListRequest,
                                                                        AuthContext authContext){
        TrainingListResponse tlr = trainerService.getTrainerTrainings(trainingListRequest, authContext);
        return ResponseEntity.ok(tlr);
    }

    @GetMapping("/trainers/{username}/trainees")
    @RequiresAuth
    public ResponseEntity<TrainerListResponse> getNotAssignedOnTraineeActiveTrainers(@PathVariable String username,
                                                                                     AuthContext authContext){
        TrainerListResponse tlr = trainerService.getAvailableTrainersForTrainee(username, authContext);
        return ResponseEntity.ok(tlr);
    }

}
