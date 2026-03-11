package com.gym.gym_integration_test.steps;

import com.gym.gym_integration_test.util.TrainingContext;
import com.gym.gym_service_component_test.util.ResponseContext;
import com.gym.trainer_analytics_service.model.MonthData;
import com.gym.trainer_analytics_service.model.TrainerTrainingSummary;
import com.gym.trainer_analytics_service.repository.TrainerTrainingSummaryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DeleteTrainingSteps {

    @Autowired
    private TrainerTrainingSummaryRepository summaryRepository;

    @Autowired
    private ResponseContext responseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private TrainingContext trainingContext;

    @Autowired
    private ObjectMapper mapper;

    @Then("training analytics will delete hours for trainer {string} on {string} to {int} minutes")
    public void trainingAnalyticsWillDeleteTrainersHours(String username, String dateString, int minutes) {
        Optional<TrainerTrainingSummary> optionalSummary = Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(200, TimeUnit.MILLISECONDS)
                .until(() -> summaryRepository.findByTrainerUsername(username), Objects::nonNull);

        assertTrue(optionalSummary.isPresent(), "TrainerTrainingSummary should exist for username " + username);

        TrainerTrainingSummary summary = optionalSummary.get();
        assertEquals(username, summary.getTrainerUsername());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime date = LocalDateTime.parse(dateString, formatter);

        Optional<MonthData> mdOpt = summary.getTrainingHours().stream()
                .filter(yd -> yd.getYear() == date.getYear())
                .flatMap(yd -> yd.getMonths().stream())
                .filter(md -> md.getMonth() == date.getMonthValue())
                .findFirst();

        assertTrue(mdOpt.isEmpty(), String.format("MonthData should not exist for username %s", username));
    }

    @When("I delete the training")
    public void iDeleteTheTraining() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(responseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder.fromPath("/trainings/{trainingUuid}")
                .buildAndExpand(trainingContext.getTrainingUuid())
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
        responseContext.setResponse(response);
    }
}
