package com.gym_service_integration_test.steps;

import com.shared_test.util.GymResponseContext;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

public class TraineeDeletionSteps {

    @Autowired
    private GymResponseContext gymResponseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @When("I delete trainee {string}")
    public void deleteTrainee(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(gymResponseContext.getToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder
                .fromPath("/trainees/{username}")
                .buildAndExpand(username)
                .toUriString();

        ResponseEntity<String> response = testRestTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);

        gymResponseContext.setResponse(response);
    }
}
