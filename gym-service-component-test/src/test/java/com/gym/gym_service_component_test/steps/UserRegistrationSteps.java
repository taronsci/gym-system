package com.gym.gym_service_component_test.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.gym.gym_service.auth.AuthContext;
import com.gym.gym_service_component_test.util.ResponseContext;
import com.gym.gym_service.data.TraineeData;
import com.gym.gym_service.data.UserData;
import com.gym.gym_service.model.Specialization;
import com.gym.gym_service.model.TrainingType;
import com.gym.gym_service.repository.TraineeRepository;
import com.gym.gym_service.repository.TrainerRepository;
import com.gym.gym_service.repository.TrainingTypeRepository;
import io.cucumber.java.After;
import io.cucumber.java.en.*;
import com.gym.gym_service.data.TrainerData;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
public class UserRegistrationSteps {

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TrainingTypeRepository trainingTypeRepository;

    @Autowired
    private ResponseContext responseContext;

    private Object registrationRequest;

    @Given("a valid trainer registration request")
    public void validTrainerRegistrationRequest() {
        TrainingType tt = new TrainingType();
        tt.setTrainingName(Specialization.GENERAL);
        trainingTypeRepository.save(tt);

        registrationRequest = new TrainerData(
                new UserData(
                        "John",
                        "Doe",
                        true
                ),
                Specialization.GENERAL
        );
    }

    @Given("a valid trainee registration request")
    public void validTraineeRegistrationRequest() {
        registrationRequest = new TraineeData(
                new UserData(
                        "John",
                        "Doe",
                        true
                ),
                LocalDate.of(2000, 12, 12),
                "10 Downing Street"
        );
    }

    @When("I send a POST request to {string}")
    public void sendTrainerPostRequest(String url) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> request = new HttpEntity<>(registrationRequest, headers);

        ResponseEntity<String> response = testRestTemplate.postForEntity(url, request, String.class);
        responseContext.setResponse(response);
    }

    @Then("the response contains a username and password")
    public void responseContainsUsername() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        AuthContext auth = mapper.readValue(responseContext.getResponse().getBody(), AuthContext.class);
        assertNotNull(auth.username());
        assertNotNull(auth.password());
    }

    @Given("a trainer registration request without last name")
    public void invalidTrainerRegistrationRequest() {
        registrationRequest = new TrainerData(
                new UserData(
                        "John",
                        null,
                        true
                ),
                Specialization.GENERAL
        );
    }

    @Given("a trainee registration request with future date of birth")
    public void invalidTraineeRegistrationRequest() {
        registrationRequest = new TraineeData(
                new UserData(
                        "John",
                        "Doe",
                        true
                ),
                LocalDate.of(10000, 12, 12),
                null
        );
    }

    @Then("the response contains validation error for {string}")
    public void responseContainsValidationError(String field) throws Exception {
        List<String> errors = mapper.readValue(
                responseContext.getResponse().getBody(),
                new TypeReference<List<String>>() {
                }
        );

        assertTrue(
                errors.stream().anyMatch(e -> e.startsWith(field + ":"))
        );
    }

}
