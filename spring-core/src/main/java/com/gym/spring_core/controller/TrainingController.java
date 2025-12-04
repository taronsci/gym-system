package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.data.TrainingListRequest;
import com.gym.spring_core.data.TrainingListResponse;
import com.gym.spring_core.data.TrainingTypeListResponse;
import com.gym.spring_core.service.TrainingService;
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
public class TrainingController {

    private TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @PostMapping("/trainings")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Add Training",
            description = "Creates a new Training"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Training created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),

    })
    public void addTraining(@Valid @RequestBody TrainingData trainingData,
                                         @RequestHeader(value = "transactionId", required = false) String transactionId,
                                         AuthContext authContext) {
        trainingService.createTraining(trainingData, authContext);
    }

    @GetMapping("/trainings/types")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Get Training Types",
            description = "Gets all training types currently available"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training types returned successfully"),
    })
    public TrainingTypeListResponse getTrainingTypes(@RequestHeader(value = "transactionId", required = false) String transactionId) {
        return trainingService.getAllTrainingTypes();
    }

    @GetMapping("/trainings/trainers")
    @RequiresAuth
    @ResponseStatus(HttpStatus.OK)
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
    public TrainingListResponse getTrainerTrainingsList(@Valid @RequestBody TrainingListRequest trainingListRequest,
                                                        AuthContext authContext) {
        log.info("Incoming request: GET /trainings/trainers");
        TrainingListResponse tlr = trainingService.getTrainerTrainingsByCriteria(trainingListRequest, authContext);

        log.info("Response: 200 OK – returned trainer={} trainings list", trainingListRequest.username());
        return tlr;
    }

    @GetMapping("/trainings/trainees")
    @RequiresAuth
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Get Trainee Trainings list",
            description = "Get the Training list of the Trainee identified by username"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training list was returned successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
    })
    public TrainingListResponse getTraineeTrainingsList(@Valid @RequestBody TrainingListRequest trainingListRequest,
                                                        AuthContext authContext) {
        log.info("Incoming request: GET /trainees/trainings");
        TrainingListResponse tlr = trainingService.getTraineeTrainingsByCriteria(trainingListRequest, authContext);

        log.info("Response: 200 OK – returned trainee={} trainer list", trainingListRequest.username());
        return tlr;
    }
}
