package com.gym_component_test.steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.gym_service.repository.TraineeRepository;
import com.gym.gym_service.repository.TrainerRepository;
import com.gym.gym_service.repository.TrainingRepository;
import com.gym.trainer_analytics_service.model.MonthData;
import com.gym.trainer_analytics_service.model.TrainerTrainingSummary;
import com.gym_component_test.util.TrainingContext;
import com.gym.gym_service.data.TrainingData;
import com.gym.gym_service.model.Specialization;
import com.gym.gym_service.repository.TrainingTypeRepository;
import com.gym.trainer_analytics_service.repository.TrainerTrainingSummaryRepository;
import com.shared_test.util.GymResponseContext;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.awaitility.Awaitility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class CreateTrainingSteps {

    @Autowired
    private TrainingTypeRepository trainingTypeRepository;

    @Autowired
    private TrainerTrainingSummaryRepository summaryRepository;

    @Autowired
    private GymResponseContext responseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private TrainingContext trainingContext;

    @Autowired
    TrainingRepository trainingRepository;

    @Autowired
    TraineeRepository traineeRepository;

    @Autowired
    TrainerRepository trainerRepository;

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

    @Then("training analytics will have hours for trainer {string} on {string} for {int} minutes")
    public void trainingAnalyticsWillHaveTrainersHours(String username, String dateString, int minutes) {
        Optional<TrainerTrainingSummary> optionalSummary = Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(200, TimeUnit.MILLISECONDS)
                .until(() -> summaryRepository.findByTrainerUsername(username), Objects::nonNull);

        assertTrue(optionalSummary.isPresent(), String.format("TrainerTrainingSummary should exist for username %s", username));

        TrainerTrainingSummary summary = optionalSummary.get();
        assertEquals(username, summary.getTrainerUsername());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime date = LocalDateTime.parse(dateString, formatter);

        Optional<MonthData> mdOpt = summary.getTrainingHours().stream()
                .filter(yd -> yd.getYear() == date.getYear())
                .flatMap(yd -> yd.getMonths().stream())
                .filter(md -> md.getMonth() == date.getMonthValue())
                .findFirst();
        assertTrue(mdOpt.isPresent(), String.format("MonthData should exist for username %s", username));

        MonthData md = mdOpt.get();

        assertEquals(minutes, md.getMinutes());
    }

    @After
    public void clearDb() {
        summaryRepository.deleteAll();
        trainingRepository.deleteAll();
        traineeRepository.deleteAll();
        trainerRepository.deleteAll();
        trainingTypeRepository.deleteAll();
    }
}
