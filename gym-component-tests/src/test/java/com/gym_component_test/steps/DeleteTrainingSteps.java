package com.gym_component_test.steps;

import com.gym_component_test.util.TrainingContext;
import com.gym_service_integration_test.util.ResponseContext;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;


public class DeleteTrainingSteps {

    @Autowired
    private ResponseContext responseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private TrainingContext trainingContext;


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
