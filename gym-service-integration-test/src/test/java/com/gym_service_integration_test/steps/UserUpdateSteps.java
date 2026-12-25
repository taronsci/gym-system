package com.gym_service_integration_test.steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.gym_service.data.*;
import com.gym.gym_service.model.Specialization;
import com.gym.gym_service.model.Trainee;
import com.gym.gym_service.model.Trainer;
import com.gym.gym_service.repository.TraineeRepository;
import com.gym.gym_service.repository.TrainerRepository;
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

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class UserUpdateSteps {

    @Autowired
    private GymResponseContext gymResponseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private ObjectMapper mapper;

    @When("I update trainee {string} with:")
    public void updateTrainee(String username, Map<String, String> fields) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(gymResponseContext.getToken());

        Trainee tr = traineeRepository.findByUsername(username).get();

        String firstName = fields.getOrDefault("firstName", tr.getFirstName());
        String lastName = fields.getOrDefault("lastName", tr.getLastName());

        Boolean active = tr.getIsActive();
        if (fields.containsKey("isActive"))
            active = Boolean.getBoolean(fields.get("isActive"));

        LocalDate birth = null;
        if (fields.containsKey("dateOfBirth"))
            birth = LocalDate.parse(fields.get("dateOfBirth"));

        TraineeData td = new TraineeData(
                new UserData(
                        firstName,
                        lastName,
                        active
                ),
                birth,
                fields.get("address")
        );

        HttpEntity<TraineeData> entity = new HttpEntity<>(td, headers);

        String url = UriComponentsBuilder
                .fromPath("/trainees/{username}")
                .buildAndExpand(username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.PUT, entity, String.class);

        gymResponseContext.setResponse(response);
    }

    @When("I update trainer {string} with:")
    public void updateTrainer(String username, Map<String, String> fields) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(gymResponseContext.getToken());

        Trainer tr = trainerRepository.findByUsername(username).get();

        String firstName = fields.getOrDefault("firstName", tr.getFirstName());
        String lastName = fields.getOrDefault("lastName", tr.getLastName());

        Boolean active = tr.getIsActive();
        if (fields.containsKey("isActive"))
            active = Boolean.getBoolean(fields.get("isActive"));

        TrainerData td = new TrainerData(
                new UserData(
                        firstName,
                        lastName,
                        active
                ),
                tr.getTrainingType().getTrainingName()
        );

        HttpEntity<TrainerData> entity = new HttpEntity<>(td, headers);

        String url = UriComponentsBuilder
                .fromPath("/trainers/{username}")
                .buildAndExpand(username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.PUT, entity, String.class);

        gymResponseContext.setResponse(response);
    }

    @Then("the trainee profile response contains:")
    public void checkTraineeFields(Map<String, String> fields) throws JsonProcessingException {
        assertNotNull(gymResponseContext.getResponse().getBody());

        TraineeProfileResponse resp = mapper.readValue(
                gymResponseContext.getResponse().getBody(),
                TraineeProfileResponse.class
        );

        checkTraineeProfileFields(resp, fields);
        boolean found = resp.username().equals(fields.get("username"));
        assertTrue(found, String.format("Expected profile for trainee %s", fields.get("username")));
    }

    @Then("the trainer profile response contains:")
    public void checkTrainerFields(Map<String, String> fields) throws JsonProcessingException {
        assertNotNull(gymResponseContext.getResponse().getBody());

        TrainerProfileResponse resp = mapper.readValue(
                gymResponseContext.getResponse().getBody(),
                TrainerProfileResponse.class
        );

        checkTrainerProfileFields(resp, fields);
        boolean found = resp.username().equals(fields.get("username"));
        assertTrue(found, String.format("Expected profile for trainer %s", fields.get("username")));
    }

    private void checkTraineeProfileFields(TraineeProfileResponse response,
                                           Map<String, String> fields) {

        if (fields.containsKey("firstName")) {
            assertEquals(fields.get("firstName"),
                    response.traineeData().userData().firstName());
        }

        if (fields.containsKey("lastName")) {
            assertEquals(fields.get("lastName"),
                    response.traineeData().userData().lastName());
        }

        if (fields.containsKey("isActive")) {
            assertEquals(Boolean.valueOf(fields.get("isActive")),
                    response.traineeData().userData().isActive());
        }

        if (fields.containsKey("dateOfBirth")) {
            LocalDate expected = LocalDate.parse(fields.get("dateOfBirth"));
            assertEquals(expected, response.traineeData().dateOfBirth());
        }

        if (fields.containsKey("address")) {
            assertEquals(fields.get("address"),
                    response.traineeData().address());
        }
    }

    private void checkTrainerProfileFields(TrainerProfileResponse response,
                                           Map<String, String> fields) {

        if (fields.containsKey("firstName")) {
            assertEquals(fields.get("firstName"),
                    response.trainerData().userData().firstName());
        }

        if (fields.containsKey("lastName")) {
            assertEquals(fields.get("lastName"),
                    response.trainerData().userData().lastName());
        }

        if (fields.containsKey("isActive")) {
            assertEquals(Boolean.valueOf(fields.get("isActive")),
                    response.trainerData().userData().isActive());
        }

        if (fields.containsKey("specialization")) {
            Specialization spec = Specialization.valueOf(fields.get("specialization"));
            assertEquals(spec, response.trainerData().specialization());
        }

    }

}
