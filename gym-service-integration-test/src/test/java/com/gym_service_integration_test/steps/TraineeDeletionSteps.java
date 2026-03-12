package com.gym_service_integration_test.steps;

import com.gym_service_integration_test.util.ResponseContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TraineeDeletionSteps {

    @Autowired
    private ResponseContext responseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @When("I delete trainee {string}")
    public void deleteTrainee(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(responseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder
                .fromPath("/gym/trainees/{username}")
                .buildAndExpand(username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);

        responseContext.setResponse(response);
    }

    @Then("the response should have no body")
    public void responseShouldHaveNoBody() {
        ResponseEntity<String> response = responseContext.getResponse();
        assertTrue(response.getBody() == null || response.getBody().isEmpty(),
                "Expected no body for 204 response");
    }
}
