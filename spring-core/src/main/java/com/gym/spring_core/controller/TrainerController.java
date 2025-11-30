package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.*;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Validated
public class TrainerController {

    private TrainerService trainerService;

    public TrainerController(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    @PostMapping("/trainers")
    @Operation(
            summary = "Trainer registration",
            description = "Creates a new Trainer"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trainer created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),

    })
    public ResponseEntity<AuthContext> registerTrainee(@Valid @RequestBody TrainerData trainerData,
                                                       @RequestHeader(value = "transactionId", required = false) String transactionId) {
        log.info("Incoming request: POST /trainers");
        Trainer tr = trainerService.createTrainer(trainerData);
        AuthContext authContext = new AuthContext(tr.getUsername(), tr.getPassword());

        log.info("Response: 201 CREATED – trainer = {} with id = {}", tr.getUsername(), tr.getUserId());
        return ResponseEntity.ok(authContext);
    }

    @GetMapping("/trainers/{username}")
    @RequiresAuth
    @Operation(
            summary = "Get Trainer profile",
            description = "Get Trainer profile identified by username"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainer profile returned successfully"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainer not found"),
    })
    public ResponseEntity<TrainerProfileResponse> getTrainerProfile(@PathVariable String username,
                                                                    @RequestHeader(value = "transactionId", required = false) String transactionId,
                                                                    AuthContext authContext) {
        log.info("Incoming request: GET /trainers/{}", username);
        TrainerProfileResponse response = trainerService.getTrainerProfile(username, authContext);

        log.info("Response: 200 OK – retrieved trainer={}", username);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/trainers/{username}")
    @RequiresAuth
    @Operation(
            summary = "Activate/Deactivate Trainer",
            description = "Sets active status of Trainer to the provided value"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainer status was set successfully"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainer not found"),
            @ApiResponse(responseCode = "409", description = "Trainer already has the requested status")
    })
    public ResponseEntity<?> activateTrainer(@PathVariable String username,
                                             @RequestBody boolean isActive,
                                             @RequestHeader(value = "transactionId", required = false) String transactionId,
                                             AuthContext authContext) {
        log.info("Incoming request: PATCH /trainers/{}/status isActive={}", username, isActive);

        if (trainerService.setActive(username, isActive, authContext)) {
            log.info("Response: 200 OK – trainer={} status set to {}", username, isActive);
            return ResponseEntity.ok().build();
        } else {
            log.info("Response: 409 CONFLICT – trainer={} already has status={}", username, isActive);
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/trainers/{username}")
    @RequiresAuth
    @Operation(
            summary = "Update Trainer profile",
            description = "Sets fields of Trainer to the provided value"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainer was updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainer not found"),
    })
    public ResponseEntity<TrainerProfileResponse> updateTrainerProfile(@PathVariable String username,
                                                                       @Valid @RequestBody TrainerData trainerData,
                                                                       @RequestHeader(value = "transactionId", required = false) String transactionId,
                                                                       AuthContext authContext) {
        log.info("Incoming request: PUT /trainers/{}", username);
        TrainerProfileResponse tpr = trainerService.updateTrainer(username, trainerData, authContext);

        log.info("Response: 200 OK – trainer={} profile updated", username);
        return ResponseEntity.ok(tpr);
    }

    @GetMapping("/trainers/trainings")
    @RequiresAuth
    @Operation(
            summary = "Get Trainer Trainings list",
            description = "Get the Training list of the Trainer identified by username"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training list was returned successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainer not found"),
    })
    public ResponseEntity<TrainingListResponse> getTrainerTrainingsList(@Valid @RequestBody TrainingListRequest trainingListRequest,
                                                                        @RequestHeader(value = "transactionId", required = false) String transactionId,
                                                                        AuthContext authContext) {
        log.info("Incoming request: GET /trainers/trainings");
        TrainingListResponse tlr = trainerService.getTrainerTrainings(trainingListRequest, authContext);

        log.info("Response: 200 OK – returned trainer={} trainings list", trainingListRequest.username());
        return ResponseEntity.ok(tlr);
    }

    @GetMapping("/trainers/{username}/trainees")
    @RequiresAuth
    @Operation(
            summary = "Get available Trainers for Trainee",
            description = "Get the available Trainers for the given Trainee identified by username"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainer list was returned successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
    })
    public ResponseEntity<TrainerListResponse> getNotAssignedOnTraineeActiveTrainers(@PathVariable String username,
                                                                                     @RequestHeader(value = "transactionId", required = false) String transactionId,
                                                                                     AuthContext authContext) {
        log.info("Incoming request: GET /trainers/{}/trainees", username);
        TrainerListResponse tlr = trainerService.getAvailableTrainersForTrainee(username, authContext);

        log.info("Response: 200 OK – returned available trainers list for trainee={}", username);
        return ResponseEntity.ok(tlr);
    }

}
