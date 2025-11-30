package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.data.TrainingData;
import com.gym.spring_core.data.TrainingTypeListResponse;
import com.gym.spring_core.service.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@Validated
public class TrainingController {

    private TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @PostMapping("/trainings")
    @Operation(
            summary = "Add Training",
            description = "Creates a new Training"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Training created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),

    })
    public ResponseEntity<?> addTraining(@Valid @RequestBody TrainingData trainingData,
                                         @RequestHeader(value = "transactionId", required = false) String transactionId,
                                         AuthContext authContext) {
        trainingService.createTraining(trainingData, authContext);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .build();
    }

    @GetMapping("/trainings/types")
    @Operation(
            summary = "Get Training Types",
            description = "Gets all training types currently available"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training types returned successfully"),
    })
    public ResponseEntity<TrainingTypeListResponse> getTrainingTypes(@RequestHeader(value = "transactionId", required = false) String transactionId) {
        return ResponseEntity.ok(trainingService.getAllTrainingTypes());
    }

}
