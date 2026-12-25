package com.gym_service_integration_test.steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.gym_service.data.*;
import com.gym.gym_service.model.*;
import com.gym.gym_service.repository.TraineeRepository;
import com.gym.gym_service.repository.TrainerRepository;
import com.gym.gym_service.repository.TrainingRepository;
import com.gym.gym_service.repository.TrainingTypeRepository;
import com.gym.gym_service.service.TraineeService;
import com.gym.gym_service.service.TrainerService;
import com.gym.gym_service.service.TrainingService;
import com.shared_test.util.GymResponseContext;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class UserTrainingSteps {
    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private TrainingService trainingService;

    @Autowired
    private TraineeService traineeService;

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private TrainingTypeRepository trainingTypeRepository;

    @Autowired
    private GymResponseContext gymResponseContext;


    @Given("a training exists between trainer {string} and trainee {string}")
    public void trainerHasTrainings(String trainerUsername, String traineeUsername) {
        long ttId = trainingTypeRepository.findByTrainingName(Specialization.GENERAL).get().getId();

        TrainingData td = new TrainingData(
                trainerUsername,
                traineeUsername,
                "Morning Session",
                ttId,
                LocalDateTime.of(2025, 10, 31, 11, 0),
                60
        );

        trainingService.createTraining(td);
    }

    @When("I request trainings for trainer {string}")
    public void clientRequestsTrainerTrainings(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(gymResponseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder.fromPath("/trainings/trainers")
                .queryParam("username", username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        gymResponseContext.setResponse(response);
    }

    @When("I request trainings for trainee {string}")
    public void clientRequestsTraineeTrainings(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(gymResponseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder.fromPath("/trainings/trainees")
                .queryParam("username", username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        gymResponseContext.setResponse(response);
    }

    @Then("the trainings list should contain the training with trainee {string}")
    public void trainerTrainingsList(String traineeUsername) throws JsonProcessingException {
        assertNotNull(gymResponseContext.getResponse().getBody());

        TrainerTrainingResponse[] resp = mapper.readValue(
                gymResponseContext.getResponse().getBody(),
                TrainerTrainingResponse[].class
        );

        assertTrue(resp.length > 0);

        boolean found = Arrays.stream(resp)
                .anyMatch(t -> t.traineeName().equals(traineeUsername));
        assertTrue(found, "Expected training with trainee " + traineeUsername);
    }

    @Then("the trainings list should contain the training with trainer {string}")
    public void traineeTrainingsList(String trainerUsername) throws JsonProcessingException {
        assertNotNull(gymResponseContext.getResponse().getBody());

        TraineeTrainingResponse[] resp = mapper.readValue(
                gymResponseContext.getResponse().getBody(),
                TraineeTrainingResponse[].class
        );

        assertTrue(resp.length > 0);

        boolean found = Arrays.stream(resp)
                .anyMatch(t -> t.trainerName().equals(trainerUsername));
        assertTrue(found, "Expected training with trainee " + trainerUsername);
    }

    @After
    public void cleanDatabase() {
        trainingRepository.deleteAll();
        traineeRepository.deleteAll();
        trainerRepository.deleteAll();
        trainingTypeRepository.deleteAll();
    }
}
