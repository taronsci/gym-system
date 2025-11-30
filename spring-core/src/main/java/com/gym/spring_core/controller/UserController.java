package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.auth.RequiresAuth;
import com.gym.spring_core.data.ChangePasswordRequest;
import com.gym.spring_core.service.TraineeService;
import com.gym.spring_core.service.TrainerService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiResponse;
//import io.swagger.annotations.ApiResponses;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@Validated
@Tag(name = "User Controller", description = "Manage users")
//@Api(produces = "application/json", value = "Operations for creating, updating, ret")
public class UserController {

    private TraineeService traineeService;
    private TrainerService trainerService;

    public UserController(TraineeService traineeService, TrainerService trainerService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
    }

    @GetMapping("/home")
    public String home() {
        return "app is running";
    }

    @GetMapping("/users/login")
    @RequiresAuth
    @Operation(
            summary = "login",
            description = "Provide username and password to login"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User login successful"),
            @ApiResponse(responseCode = "401", description = "User login failed")
    })
    public ResponseEntity<?> login(@Valid @RequestBody AuthContext authContext,
                                   @RequestHeader(value = "transactionId", required = false) String transactionId) {
        return ResponseEntity.ok().build();
    }

    @PutMapping("/users/login")
    @RequiresAuth
    @Operation(
            summary = "change password",
            description = "Provide username, password and new password to change password"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password change successful"),
            @ApiResponse(responseCode = "401", description = "User verification failed")
    })
    public ResponseEntity<?> changeLogin(@Valid @RequestBody ChangePasswordRequest passwordRequest,
                                         @RequestHeader(value = "transactionId", required = false) String transactionId,
                                         AuthContext authContext) {
        if (trainerService.existsByUsername(authContext))
            trainerService.setPassword(passwordRequest.newPassword(), authContext);
        else if (traineeService.existsByUsername(authContext))
            traineeService.setPassword(passwordRequest.newPassword(), authContext);

        return ResponseEntity.ok().build();
    }

}
