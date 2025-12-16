package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.data.*;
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
@RequestMapping("/trainers")
public class TrainerController {

    private TrainerService trainerService;

    public TrainerController(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Trainer registration",
            description = "Creates a new Trainer"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trainer created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),

    })
    public AuthContext registerTrainer(@Valid @RequestBody TrainerData trainerData) {
        log.info("Incoming request: POST /trainers");
        AuthContext authContext = trainerService.createTrainer(trainerData);

        log.info("Response: 201 CREATED – trainer = {}", authContext.username());
        return authContext;
    }

    @GetMapping("/{username}")
    @Operation(
            summary = "Get Trainer profile",
            description = "Get Trainer profile identified by username"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainer profile returned successfully"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainer not found"),
    })
    public TrainerProfileResponse getTrainerProfile(@PathVariable String username) {
        log.info("Incoming request: GET /trainers/{}", username);
        TrainerProfileResponse response = trainerService.getTrainerProfile(username);

        log.info("Response: 200 OK – retrieved trainer={}", username);
        return response;
    }

    @PatchMapping("/{username}")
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
    public void activateTrainer(@PathVariable String username,
                                @RequestBody boolean isActive) {
        log.info("Incoming request: PATCH /trainers/{}/status isActive={}", username, isActive);

        trainerService.setActive(username, isActive);
        log.info("Response: 200 OK – trainer={} status set to {}", username, isActive);
    }

    @PutMapping("/{username}")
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
    public TrainerProfileResponse updateTrainerProfile(@PathVariable String username,
                                                       @Valid @RequestBody TrainerData trainerData) {
        log.info("Incoming request: PUT /trainers/{}", username);
        TrainerProfileResponse tpr = trainerService.updateTrainer(username, trainerData);

        log.info("Response: 200 OK – trainer={} profile updated", username);
        return tpr;
    }

    @GetMapping("/{username}/trainees")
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
    public TrainerListResponse getNotAssignedOnTraineeActiveTrainers(@PathVariable String username) {
        log.info("Incoming request: GET /trainers/{}/trainees", username);
        TrainerListResponse tlr = trainerService.getAvailableTrainersForTrainee(username);

        log.info("Response: 200 OK – returned available trainers list for trainee={}", username);
        return tlr;
    }

}
