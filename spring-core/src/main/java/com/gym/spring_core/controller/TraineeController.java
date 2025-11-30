package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.*;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.service.TraineeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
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
public class TraineeController {

    private TraineeService traineeService;

    public TraineeController(TraineeService traineeService) {
        this.traineeService = traineeService;
    }

    @PostMapping("/trainees")
    @Operation(
            summary = "Trainee registration",
            description = "Creates a new Trainee"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trainee created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
    })
    public ResponseEntity<AuthContext> registerTrainee(@Valid @RequestBody TraineeData traineeData,
                                                       @RequestHeader(value = "transactionId", required = false) String transactionId) {
        log.info("Incoming request: POST /trainees");
        Trainee tr = traineeService.createTrainee(traineeData);
        AuthContext authContext = new AuthContext(tr.getUsername(), tr.getPassword());

        log.info("Response: 201 CREATED – trainee={} with id={}", tr.getUsername(), tr.getUserId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authContext);
    }

    @GetMapping("/trainees/{username}")
    @RequiresAuth
    @Operation(
            summary = "Get Trainee profile",
            description = "Get Trainee profile identified by username"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee profile returned successfully"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
    })
    public ResponseEntity<TraineeProfileResponse> getTraineeProfile(@PathVariable String username,
                                                                    @RequestHeader(value = "transactionId", required = false) String transactionId,
                                                                    AuthContext authContext) {
        log.info("Incoming request: GET /trainees/{}", username);
        TraineeProfileResponse response = traineeService.getTraineeProfile(username, authContext);

        log.info("Response: 200 OK – retrieved trainee={}", username);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/trainees/{username}/status")
    @RequiresAuth
    @Operation(
            summary = "Activate/Deactivate Trainee",
            description = "Sets active status of Trainee to the provided value"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee status was set successfully"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
            @ApiResponse(responseCode = "409", description = "Trainee already has the requested status")
    })
    public ResponseEntity<?> activateTrainee(@PathVariable String username,
                                             @RequestParam @Schema(description = "Set to true to activate, false to deactivate") boolean isActive,
                                             @RequestHeader(value = "transactionId", required = false) String transactionId,
                                             AuthContext authContext) {
        log.info("Incoming request: PATCH /trainees/{}/status isActive={}", username, isActive);

        if (traineeService.setActive(username, isActive, authContext)) {
            log.info("Response: 200 OK – trainee={} status set to {}", username, isActive);
            return ResponseEntity.ok().build();
        } else {
            log.info("Response: 409 CONFLICT – trainee={} already has status={}", username, isActive);
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/trainees/{username}")
    @RequiresAuth
    @Operation(
            summary = "Update Trainee profile",
            description = "Sets fields of Trainee to the provided value"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee was updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
    })
    public ResponseEntity<TraineeProfileResponse> updateTraineeProfile(@PathVariable String username,
                                                                       @Valid @RequestBody TraineeData traineeData,
                                                                       @RequestHeader(value = "transactionId", required = false) String transactionId,
                                                                       AuthContext authContext) {
        log.info("Incoming request: PUT /trainees/{}", username);
        TraineeProfileResponse tpr = traineeService.updateTrainee(username, traineeData, authContext);

        log.info("Response: 200 OK – trainee={} profile updated", username);
        return ResponseEntity.ok(tpr);
    }

    @DeleteMapping("/trainees/{username}")
    @RequiresAuth
    @Operation(
            summary = "Delete Trainee profile",
            description = "Deletes the Trainee identified by username"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Trainee was deleted successfully"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
    })
    public ResponseEntity<?> deleteTraineeProfile(@PathVariable String username,
                                                  @RequestHeader(value = "transactionId", required = false) String transactionId,
                                                  AuthContext authContext) {
        log.info("Incoming request: DELETE /trainees/{}", username);
        traineeService.deleteTraineeByUsername(username, authContext);

        log.info("Response: 204 NO CONTENT – trainee={} profile deleted", username);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    @PutMapping("trainees/{username}/trainer")
    @RequiresAuth
    @Operation(
            summary = "Update Trainee Trainers list",
            description = "Updates the Trainer list of the Trainee identified by username"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainer list was updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "User verification failed"),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
    })
    public ResponseEntity<TrainerListResponse> updateTraineeTrainerList(@PathVariable String username,
                                                                        @Valid @RequestBody TrainerListRequest trainerListRequest,
                                                                        @RequestHeader(value = "transactionId", required = false) String transactionId,
                                                                        AuthContext authContext) {
        log.info("Incoming request: PUT /trainees/{}/trainer", username);
        TrainerListResponse tlr = traineeService.addTrainers(username, trainerListRequest, authContext);

        log.info("Response: 200 OK – trainee={} trainer list updated", username);
        return ResponseEntity.ok(tlr);
    }

    @GetMapping("/trainees/trainings")
    @RequiresAuth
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
    public ResponseEntity<TrainingListResponse> getTraineeTrainingsList(@Valid @RequestBody TrainingListRequest trainingListRequest,
                                                                        @RequestHeader(value = "transactionId", required = false) String transactionId,
                                                                        AuthContext authContext) {
        log.info("Incoming request: GET /trainees/trainings");
        TrainingListResponse tlr = traineeService.getTraineeTrainings(trainingListRequest, authContext);

        log.info("Response: 200 OK – returned trainee={} trainer list", trainingListRequest.username());
        return ResponseEntity.ok(tlr);
    }

}
