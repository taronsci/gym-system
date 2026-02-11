package com.gym.gym_service.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.gym_service.data.TrainingData;
import com.gym.gym_service.data.*;
import com.gym.gym_service.model.Training;
import com.gym.gym_service.model.TrainingType;
import com.gym.gym_service.service.TrainingSagaOrchestrator;
import com.gym.gym_service.service.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.jms.JMSException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@Validated
@RequestMapping("/trainings")
public class TrainingController {

    private TrainingService trainingService;
    private TrainingSagaOrchestrator trainingSagaOrchestrator;

    public TrainingController(TrainingService trainingService,
                              TrainingSagaOrchestrator trainingSagaOrchestrator) {
        this.trainingService = trainingService;
        this.trainingSagaOrchestrator = trainingSagaOrchestrator;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Add Training",
            description = "Creates a new Training"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Training created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "409", description = "Training created with FAILED status due to downstream service unavailability")
    })
    public UUID addTraining(@Valid @RequestBody TrainingData trainingData) {
        log.info("Incoming request: POST /trainings");
        Training tr = trainingSagaOrchestrator.createTrainingSaga(trainingData);

        log.info("Response: 201 CREATED - returned training uuid {}", tr.getUuid());
        return tr.getUuid();
    }

    @GetMapping("/types")
    @Operation(
            summary = "Get Training Types",
            description = "Gets all training types currently available"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training types returned successfully"),
    })
    public List<TrainingType> getTrainingTypes() {
        log.info("Incoming request: GET /trainings/types");
        List<TrainingType> types = trainingService.getAllTrainingTypes();

        log.info("Response: 200 OK – returned training types");
        return types;
    }

    @GetMapping("/trainers")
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
    public List<TrainerTrainingResponse> getTrainerTrainingsList(@Valid @ModelAttribute TrainingsCriteria trainingsCriteria) {
        log.info("Incoming request: GET /trainings/trainers");
        List<TrainerTrainingResponse> tlr = trainingService.getTrainerTrainingsByCriteria(trainingsCriteria);

        log.info("Response: 200 OK – returned trainer={} trainings list", trainingsCriteria.username());
        return tlr;
    }

    @GetMapping("/trainees")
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
    public List<TraineeTrainingResponse> getTraineeTrainingsList(@Valid @ModelAttribute TrainingsCriteria trainingsCriteria) {
        log.info("Incoming request: GET /trainings/trainees");
        List<TraineeTrainingResponse> tlr = trainingService.getTraineeTrainingsByCriteria(trainingsCriteria);

        log.info("Response: 200 OK – returned trainee={} trainer list", trainingsCriteria.username());
        return tlr;
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete Training",
            description = "Deletes the Training identified by uuid"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Training was deleted successfully"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Training not found. The training may not exist in this service or in a downstream service."),
            @ApiResponse(responseCode = "409", description = "Training marked as DELETED but not removed due to downstream service unavailability")
    })
    public void deleteTraining(@PathVariable UUID uuid) {
        log.info("Incoming request: DELETE /training/{}", uuid);
        trainingSagaOrchestrator.deleteTrainingSaga(uuid);
        log.info("Response: 204 NO CONTENT – training deleted");
    }

    @GetMapping("/trainers/{username}/hours")
    @Operation(
            summary = "Get Trainer Trainings summary",
            description = "Get the Training hours of the Trainer identified by username"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainings summary was returned successfully"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainer not found. The trainer may not exist in this service or in a downstream service."),
            @ApiResponse(responseCode = "409", description = "Training analytics receival failed due to downstream service unavailability")
    })
    public List<TrainingMonthlyDurationResponse> getTrainerTrainingHourSummary(@PathVariable String username) throws JMSException, JsonProcessingException {
        log.info("Incoming request: GET /trainings/trainers/{username}/hours");
        List<TrainingMonthlyDurationResponse> resp = trainingService.getTrainerTrainingHoursSummary(username);

        log.info("Response: 200 OK – returned trainer={} summary list", username);
        return resp;
    }
}
