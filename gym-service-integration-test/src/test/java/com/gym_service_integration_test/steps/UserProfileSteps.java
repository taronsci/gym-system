package com.gym_service_integration_test.steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.gym_service.data.TraineeProfileResponse;
import com.gym.gym_service.data.TrainerProfileResponse;
import com.shared_test.util.GymResponseContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;


import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserProfileSteps {

    @Autowired
    private GymResponseContext gymResponseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private ObjectMapper mapper;

    @When("I request profile for trainee {string}")
    public void getTraineeProfile(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(gymResponseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder
                .fromPath("/trainees/{username}")
                .buildAndExpand(username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        gymResponseContext.setResponse(response);
    }

    @Then("the profile should contain information about trainee {string}")
    public void profileShouldBeTrainee(String traineeUsername) throws JsonProcessingException {
        assertNotNull(gymResponseContext.getResponse().getBody());

        TraineeProfileResponse resp = mapper.readValue(
                gymResponseContext.getResponse().getBody(),
                TraineeProfileResponse.class
        );

        boolean found = resp.username().equals(traineeUsername);
        assertTrue(found, String.format("Expected profile for trainee %s", traineeUsername));
    }

    @When("I request profile for trainer {string}")
    public void getTrainerProfile(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(gymResponseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder
                .fromPath("/trainers/{username}")
                .buildAndExpand(username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        gymResponseContext.setResponse(response);
    }

    @Then("the profile should contain information about trainer {string}")
    public void profileShouldBeTrainer(String trainerUsername) throws JsonProcessingException {
        assertNotNull(gymResponseContext.getResponse().getBody());

        TrainerProfileResponse resp = mapper.readValue(
                gymResponseContext.getResponse().getBody(),
                TrainerProfileResponse.class
        );

        boolean found = resp.username().equals(trainerUsername);
        assertTrue(found, String.format("Expected profile for trainer %s", trainerUsername));
    }

}
