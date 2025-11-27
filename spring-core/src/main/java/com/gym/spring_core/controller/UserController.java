package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.ChangePasswordRequest;
import com.gym.spring_core.service.TraineeService;
import com.gym.spring_core.service.TrainerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class UserController {

    private TraineeService traineeService;
    private TrainerService trainerService;

    public UserController(TraineeService traineeService, TrainerService trainerService){
        this.traineeService = traineeService;
        this.trainerService = trainerService;
    }

    @GetMapping("users/login")
    @RequiresAuth
    public ResponseEntity<?> login(@Valid @RequestBody AuthContext authContext){
        return ResponseEntity.ok().build();
    }

    @PutMapping("users/login")
    @RequiresAuth
    public ResponseEntity<?> changeLogin(@Valid @RequestBody ChangePasswordRequest passwordRequest,
                                         AuthContext authContext){
        if(trainerService.existsByUsername(authContext))
            trainerService.setPassword(passwordRequest.newPassword(), authContext);
        else if(traineeService.existsByUsername(authContext))
            traineeService.setPassword(passwordRequest.newPassword(), authContext);

        return ResponseEntity.ok().build();
    }

}
