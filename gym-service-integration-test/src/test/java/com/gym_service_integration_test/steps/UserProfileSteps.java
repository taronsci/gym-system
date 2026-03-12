package com.gym_service_integration_test.steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym_service_integration_test.util.ResponseContext;
import com.gym.gym_service.data.TraineeProfileResponse;
import com.gym.gym_service.data.TrainerProfileResponse;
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
    private ResponseContext responseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private ObjectMapper mapper;

    @When("I request profile for trainee {string}")
    public void getTraineeProfile(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(responseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder
                .fromPath("/gym/trainees/{username}")
                .buildAndExpand(username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        responseContext.setResponse(response);
    }

    @Then("the profile should contain information about trainee {string}")
    public void profileShouldBeTrainee(String traineeUsername) throws JsonProcessingException {
        assertNotNull(responseContext.getResponse().getBody());

        TraineeProfileResponse resp = mapper.readValue(
                responseContext.getResponse().getBody(),
                TraineeProfileResponse.class
        );

        boolean found = resp.username().equals(traineeUsername);
        assertTrue(found, String.format("Expected profile for trainee %s", traineeUsername));
    }

    @When("I request profile for trainer {string}")
    public void getTrainerProfile(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(responseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder
                .fromPath("/gym/trainers/{username}")
                .buildAndExpand(username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        responseContext.setResponse(response);
    }

    @Then("the profile should contain information about trainer {string}")
    public void profileShouldBeTrainer(String trainerUsername) throws JsonProcessingException {
        assertNotNull(responseContext.getResponse().getBody());

        TrainerProfileResponse resp = mapper.readValue(
                responseContext.getResponse().getBody(),
                TrainerProfileResponse.class
        );

        boolean found = resp.username().equals(trainerUsername);
        assertTrue(found, String.format("Expected profile for trainer %s", trainerUsername));
    }

}
