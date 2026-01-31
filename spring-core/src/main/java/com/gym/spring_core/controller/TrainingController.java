package com.gym.spring_core.controller;

import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.data.*;
import com.gym.spring_core.model.TrainingType;
import com.gym.spring_core.service.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@Validated
@RequestMapping("/trainings")
public class TrainingController {

    private TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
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

    })
    public void addTraining(@Valid @RequestBody TrainingData trainingData) {
        trainingService.createTraining(trainingData);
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
        return trainingService.getAllTrainingTypes();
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

    @DeleteMapping("/{trainee}/{trainer}/{date}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete Training",
            description = "Deletes the Training identified by trainee username, trainer username and training date"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Training was deleted successfully"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Training not found. The training may not exist in this service or in a downstream service."),
            @ApiResponse(responseCode = "409", description = "The requested change would result in negative training hours. This may be due to business constraints in a downstream service."),
    })
    public void deleteTraining(@PathVariable String trainee,
                               @PathVariable String trainer,
                               @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        log.info("Incoming request: DELETE /training/{}/{}/{}", trainee, trainer, date);
        trainingService.deleteTraining(trainee, trainer, date);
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
    })
    public List<TrainingMonthlyDurationResponse> getTrainerTrainingHourSummary(@PathVariable String username) {
        log.info("Incoming request: GET /trainings/trainers/{username}/hours");
        List<TrainingMonthlyDurationResponse> resp = trainingService.getTrainerTrainingHoursSummary(username);

        log.info("Response: 200 OK – returned trainer={} summary list", username);
        return resp;
    }
}
