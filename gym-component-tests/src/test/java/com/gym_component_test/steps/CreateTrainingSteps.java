package com.gym_component_test.steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym_component_test.util.TrainingContext;
import com.gym.gym_service.data.TrainingData;
import com.gym.gym_service.model.Specialization;
import com.gym.gym_service.repository.TrainingTypeRepository;
import com.gym_service_integration_test.util.ResponseContext;
import com.gym.trainer_analytics_service.repository.TrainerTrainingSummaryRepository;
import io.cucumber.java.After;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;


public class CreateTrainingSteps {

    @Autowired
    private TrainingTypeRepository trainingTypeRepository;

    @Autowired
    private TrainerTrainingSummaryRepository summaryRepository;

    @Autowired
    private ResponseContext responseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private TrainingContext trainingContext;

    @When("I create a training between trainer {string} and trainee {string} on {string} for {int} minutes")
    public void createTraining(String trainerUsername, String traineeUsername, String dateString, int duration) throws JsonProcessingException {
        long ttId = trainingTypeRepository.findByTrainingName(Specialization.GENERAL).get().getId();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime date = LocalDateTime.parse(dateString, formatter);

        TrainingData td = new TrainingData(
                trainerUsername,
                traineeUsername,
                "Morning Session",
                ttId,
                date,
                duration
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(responseContext.getToken());
        HttpEntity<TrainingData> entity = new HttpEntity<>(td, headers);

        String url = UriComponentsBuilder.fromPath("/trainings")
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        responseContext.setResponse(response);

        if (response.getStatusCode().value() == 201) {
            UUID id = mapper.readValue(
                    responseContext.getResponse().getBody(),
                    UUID.class
            );
            trainingContext.setTrainingUuid(id);
        }
    }

    @After
    public void clearDb() {
        summaryRepository.deleteAll();
    }
}
