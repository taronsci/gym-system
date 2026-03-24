package com.analytics_integration_test.steps;

import com.analytics_integration_test.utils.RequestMapper;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.trainer_analytics_service.messaging.TrainerAnalyticsReceiver;
import com.gym.trainer_analytics_service.model.MonthData;
import com.gym.trainer_analytics_service.model.TrainerTrainingSummary;
import com.gym.trainer_analytics_service.repository.TrainerTrainingSummaryRepository;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.awaitility.Awaitility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MessagingSteps {

    @Autowired
    private TrainerTrainingSummaryRepository summaryRepository;

    @Autowired
    private TrainerAnalyticsReceiver trainerAnalyticsReceiver;


    @When("a trainer creation request is received with the following details:")
    public void aTrainerCreationRequestIsReceivedWithTheFollowingDetails(Map<String, String> fields) {
        TrainerHoursAddRequest addRequest = RequestMapper.toAddRequest(fields);
        Message<TrainerHoursAddRequest> message = MessageBuilder.withPayload(addRequest).build();

        trainerAnalyticsReceiver.receiveMessage(message);
    }

    @When("a trainer deletion request is received with the following details:")
    public void aTrainerDeletionRequestIsReceivedWithTheFollowingDetails(Map<String, String> fields) {
        TrainerHoursDeleteRequest deleteRequest = RequestMapper.toDeleteRequest(fields);
        Message<TrainerHoursDeleteRequest> message = MessageBuilder.withPayload(deleteRequest).build();

        trainerAnalyticsReceiver.receiveMessage(message);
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
}
