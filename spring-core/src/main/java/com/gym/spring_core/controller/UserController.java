package com.gym.spring_core.controller;

import com.gym.spring_core.auth.AuthContext;
import com.gym.spring_core.data.ChangePasswordRequest;
import com.gym.spring_core.exception.InvalidCredentialsException;
import com.gym.spring_core.security.JwtBlackList;
import com.gym.spring_core.security.JwtUtil;
import com.gym.spring_core.service.LoginAttemptService;
import com.gym.spring_core.service.TraineeService;
import com.gym.spring_core.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;


@RestController
@Validated
@Tag(name = "User Controller", description = "Manage users")
@RequestMapping("users/")
public class UserController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final JwtBlackList jwtBlackList;
    private LoginAttemptService loginAttemptService;
    private TraineeService traineeService;
    private TrainerService trainerService;

    public UserController(TraineeService traineeService,
                          TrainerService trainerService,
                          AuthenticationManager authManager,
                          JwtUtil jwtUtil,
                          JwtBlackList jwtBlackList,
                          LoginAttemptService loginAttemptService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.jwtBlackList = jwtBlackList;
        this.loginAttemptService = loginAttemptService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "login",
            description = "Provide username and password to login"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User login successful"),
            @ApiResponse(responseCode = "401", description = "User login failed")
    })
    public ResponseEntity<?> login(@Valid @RequestBody AuthContext authContext) {
        if (loginAttemptService.isBlocked(authContext.username())) {
            throw new InvalidCredentialsException("User blocked. Try again in 5 minutes.");
        }

        try {
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authContext.username(), authContext.password())
            );

            var user = (User) auth.getPrincipal();
            String token = jwtUtil.generateToken(user.getUsername());

            loginAttemptService.loginSucceeded(user.getUsername());

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", String.format("Bearer %s", token));

            return ResponseEntity.ok()
                    .headers(headers)
                    .build();

        } catch (AuthenticationException e) {
            loginAttemptService.loginFailed(authContext.username());

            if (loginAttemptService.isBlocked(authContext.username())) {
                throw new InvalidCredentialsException("User blocked. Try again in 5 minutes.");
            }

            throw new InvalidCredentialsException();
        }
    }

    @PostMapping("/logout")
    @Operation(
            summary = "logout",
            description = "logout from the service"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User log out successful"),
            @ApiResponse(responseCode = "401", description = "User log out failed")
    })
    public void logout(HttpServletRequest request) {
        Optional.ofNullable(request.getHeader("Authorization"))
                .filter(header -> header.startsWith("Bearer "))
                .map(header -> {
                    String token = header.substring(7);
                    long expiration = jwtUtil.extractExpiration(token).getTime();
                    jwtBlackList.blacklistToken(token, expiration);
                    return null;
                });
    }

    @PutMapping("/password")
    @Operation(
            summary = "change password",
            description = "Provide username, password and new password to change password"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password change successful"),
            @ApiResponse(responseCode = "401", description = "User verification failed")
    })
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest passwordRequest) {
        AuthContext authContext = new AuthContext(passwordRequest.username(), passwordRequest.oldPassword());
        if (trainerService.existsByUsername(authContext.username())) {
            trainerService.setPassword(passwordRequest.newPassword(), authContext);
        } else if (traineeService.existsByUsername(authContext.username())) {
            traineeService.setPassword(passwordRequest.newPassword(), authContext);
        }

        return ResponseEntity.ok().build();
    }

}
