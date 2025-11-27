package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.*;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.service.TraineeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class TraineeController {

    private TraineeService traineeService;

    public TraineeController(TraineeService traineeService) {
        this.traineeService = traineeService;
    }

    @PostMapping("/trainees")
    public ResponseEntity<AuthContext> registerTrainee(@Valid @RequestBody TraineeData traineeData) {
        Trainee tr = traineeService.createTrainee(traineeData);

        AuthContext authContext = new AuthContext(tr.getUsername(), tr.getPassword());
        return ResponseEntity.ok(authContext);
    }

    @GetMapping("/trainees/{username}")
    @RequiresAuth
    public ResponseEntity<TraineeProfileResponse> getTraineeProfile(@PathVariable String username,
                                                                    AuthContext authContext) {
        TraineeProfileResponse response = traineeService.getTraineeProfile(username, authContext);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/trainees/{username}")
    @RequiresAuth
    public ResponseEntity<?> activateTrainee(@PathVariable String username,
                                             @RequestBody boolean isActive,
                                             AuthContext authContext) {
        if (traineeService.setActive(username, isActive, authContext))
            return ResponseEntity.ok().build();
        else
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @PutMapping("/trainees/{username}")
    @RequiresAuth
    public ResponseEntity<TraineeProfileResponse> updateTraineeProfile(@PathVariable String username,
                                                                       @Valid @RequestBody TraineeData traineeData,
                                                                       AuthContext authContext){
        TraineeProfileResponse tpr = traineeService.updateTrainee(username, traineeData, authContext);
        return ResponseEntity.ok(tpr);
    }

    @DeleteMapping("/trainees/{username}")
    @RequiresAuth
    public ResponseEntity<?> deleteTraineeProfile(@PathVariable String username,
                                                  AuthContext authContext){
        traineeService.deleteTraineeByUsername(username, authContext);
        return ResponseEntity.ok().build();
    }

    @PutMapping("trainees/{username}/trainer")
    @RequiresAuth
    public ResponseEntity<TrainerListResponse> updateTraineeTrainerList(@PathVariable String username,
                                                        @Valid @RequestBody TrainerListRequest trainerListRequest,
                                                        AuthContext authContext){
        TrainerListResponse tlr = traineeService.addTrainers(username, trainerListRequest, authContext);
        return ResponseEntity.ok(tlr);
    }

    @GetMapping("/trainees/trainings")
    @RequiresAuth
    public ResponseEntity<TrainingListResponse> getTraineeTrainingsList(@Valid @RequestBody TrainingListRequest trainingListRequest,
                                                                        AuthContext authContext){
        TrainingListResponse tlr = traineeService.getTraineeTrainings(trainingListRequest, authContext);
        return ResponseEntity.ok(tlr);
    }

}
