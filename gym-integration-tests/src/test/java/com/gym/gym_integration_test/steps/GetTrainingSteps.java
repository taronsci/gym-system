package com.gym.gym_integration_test.steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.dto.YearDataResponse;
import com.gym.gym_integration_test.util.SummaryScenarioContext;
import com.gym.gym_service.auth.AuthContext;
import com.gym.gym_service.data.TraineeData;
import com.gym.gym_service.data.TrainingData;
import com.gym.gym_service.data.UserData;
import com.gym.gym_service.model.Specialization;
import com.gym.gym_service.model.Training;
import com.gym.gym_service.repository.TrainingTypeRepository;
import com.gym.gym_service.service.TraineeService;
import com.gym.gym_service.service.TrainingSagaOrchestrator;
import com.gym.gym_service_component_test.util.ResponseContext;
import com.gym.trainer_analytics_service.repository.TrainerTrainingSummaryRepository;
import com.gym.trainer_analytics_service.service.TrainerAnalyticsService;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GetTrainingSteps {
    @Autowired
    private TrainerTrainingSummaryRepository summaryRepository;

    @Autowired
    private ResponseContext responseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private SummaryScenarioContext summaryScenarioContext;

    @Autowired
    private TraineeService traineeService;

    @Autowired
    private TrainingSagaOrchestrator trainingSaga;

    @Autowired
    private TrainingTypeRepository trainingTypeRepository;

    @Autowired
    private TrainerAnalyticsService trainerAnalyticsService;

    @And("a trainee exists")
    public void aTraineeExists() {
        String firstN = UUID.randomUUID().toString().substring(0, 5);
        String lastN = UUID.randomUUID().toString().substring(0, 5);

        TraineeData td = new TraineeData(
                new UserData(
                        firstN,
                        lastN,
                        true
                ),
                LocalDate.of(1990, 1, 1),
                "123 Street"
        );

        AuthContext auth = traineeService.createTrainee(td);
        summaryScenarioContext.setTraineeAuth(auth.username());
    }

    @Given("a training exists between trainer {string} and that trainee on {string} for {int} minutes")
    public void trainingExists(String trainerUsername, String dateString, int duration) {
        long ttId = trainingTypeRepository.findByTrainingName(Specialization.GENERAL).get().getId();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime date = LocalDateTime.parse(dateString, formatter);

        TrainingData td = new TrainingData(
                trainerUsername,
                summaryScenarioContext.getTraineeUsername(),
                "Morning Session",
                ttId,
                date,
                duration
        );

        Training t = trainingSaga.createTrainingSaga(td);
        summaryScenarioContext.addTraining(t);
    }

    @When("I request trainer summary for trainer {string}")
    public void iRequestTrainerSummaryFor(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(responseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder.fromPath("/trainings/trainers/{username}/summary")
                .buildAndExpand(username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        responseContext.setResponse(response);
    }

    @Then("the response should contain the training summary for trainer {string}")
    public void theResponseShouldContainTheTrainingSummaryForTrainer(String username) throws JsonProcessingException {
        assertNotNull(responseContext.getResponse().getBody());
        YearDataResponse[] resp = mapper.readValue(
                responseContext.getResponse().getBody(),
                YearDataResponse[].class
        );
        assertTrue(resp.length > 0);

        List<Training> trainings = summaryScenarioContext.getTrainings();

        Map<YearMonth, Integer> expected = trainings.stream()
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(t.getTrainingDate()),
                        Collectors.summingInt(Training::getTrainingDuration)
                ));


        Map<YearMonth, Integer> actual = Arrays.stream(resp)
                .flatMap(y -> y.months().stream()
                        .map(m -> Map.entry(
                                YearMonth.of(y.year(), m.month()),
                                m.minutes()
                        )))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));

        assertThat(actual).isEqualTo(expected);
    }

}
