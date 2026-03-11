package com.gym.gym_service_component_test.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.gym_service.auth.AuthContext;
import com.gym.gym_service_component_test.util.ResponseContext;
import com.gym.gym_service.repository.TraineeRepository;
import com.gym.gym_service.repository.TrainerRepository;
import com.gym.gym_service_component_test.util.LoginHelper;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class UserLoginSteps {

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private ResponseContext responseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    LoginHelper loginHelper;

    @When("user {string} tries to log in")
    public void userLogin(String username) {
        ResponseEntity<String> response = loginHelper.login();
        responseContext.setResponse(response);
    }

    @When("user {string} tries to log in with incorrect password")
    public void userLoginBadPass(String username) {
        String password = responseContext.getAuthContext().password();
        String incorrectPass = password.substring(4).concat("random");
        AuthContext incorrect = new AuthContext(
                username, incorrectPass
        );
        responseContext.setAuthContext(incorrect);
        ResponseEntity<String> response = loginHelper.login();
        responseContext.setResponse(response);
    }

    @Then("the response contains a jwt token")
    public void responseHasJwtToken() {
        assertFalse(responseContext.getToken().isBlank());
    }
}
