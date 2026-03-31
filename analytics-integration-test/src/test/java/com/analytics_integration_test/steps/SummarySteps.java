package com.analytics_integration_test.steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.YearDataResponse;
import com.gym.trainer_analytics_service.repository.TrainerTrainingSummaryRepository;
import com.gym.trainer_analytics_service.service.TrainerAnalyticsService;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SummarySteps {

    @Autowired
    private TrainerAnalyticsService trainerAnalyticsService;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    ObjectMapper mapper;

    @Autowired
    private TrainerTrainingSummaryRepository summaryRepository;

    private Map<LocalDateTime, Integer> data;
    private ResponseEntity<String> response;

    private String apiKeyValue;
    private String apiKeyHeader = "X-API-KEY";

    @Given("trainer {string} exists in database with the following trainings:")
    public void trainerExistsInDatabaseWithRegisteredHours(String username, Map<String, Integer> fields) {
        String[] names = username.split("\\.");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        Map<LocalDateTime, Integer> summary = new HashMap<>();
        fields.forEach((key, value) ->
                summary.put(
                        LocalDateTime.parse(key, formatter),
                        value
                )
        );
        data = summary;

        List<TrainerHoursAddRequest> reqs = new ArrayList<>();
        summary.forEach((key, value) -> {
            TrainerHoursAddRequest req = new TrainerHoursAddRequest(
                    username,
                    names[0],
                    names[1],
                    true,
                    key,
                    value
            );
            reqs.add(req);
        });

        reqs.forEach(t -> trainerAnalyticsService.addTrainerSummary(t));
    }


    @When("I request summary for trainer {string}")
    public void iRequestSummaryForTrainer(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(apiKeyHeader, apiKeyValue);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder
                .fromPath("/trainers/training-summary/{username}")
                .buildAndExpand(username)
                .toUriString();

        response = testRestTemplate.exchange(url, HttpMethod.GET, entity, String.class);
    }

    @Then("The response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        Assertions.assertEquals(status, response.getStatusCode().value(),
                String.format("Expected HTTP status %s but got %s", status, response.getStatusCode().value()));
    }

    @Then("the response should contain the summary")
    public void theResponseShouldContainHoursFor() throws JsonProcessingException {
        assertNotNull(response.getBody());

        System.out.println(response.getBody());

        YearDataResponse[] resp = mapper.readValue(
                response.getBody(),
                YearDataResponse[].class
        );

        assertTrue(resp.length > 0);

        Map<YearMonth, Integer> expected = data.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> YearMonth.from(e.getKey()),
                        Map.Entry::getValue,
                        Integer::sum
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

    @After
    public void clearDb() {
        summaryRepository.deleteAll();
    }

    @Given("trainer {string} does not exist in database")
    public void trainerDoesNotExistInDatabase(String username) {
        summaryRepository.findByTrainerUsername(username)
                .ifPresent(t -> summaryRepository.delete(t));
    }

    @And("the api-key is invalid")
    public void theApiKeyIsInvalid() {
        apiKeyValue = "invalidKey";
    }

    @And("the api-key is valid")
    public void theApiKeyIsValid() {
        apiKeyValue = "secretkey";
    }
}
