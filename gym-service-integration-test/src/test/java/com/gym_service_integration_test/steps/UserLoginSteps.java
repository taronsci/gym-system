package com.gym_service_integration_test.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.gym_service.auth.AuthContext;
import com.gym.gym_service.repository.TraineeRepository;
import com.gym.gym_service.repository.TrainerRepository;
import com.shared_test.util.GymResponseContext;
import com.shared_test.util.LoginHelper;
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
    private GymResponseContext gymResponseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    LoginHelper gymLoginHelper;

    @When("user {string} tries to log in")
    public void userLogin(String username) {
        ResponseEntity<String> response = gymLoginHelper.login();
        gymResponseContext.setResponse(response);
    }

    @When("user {string} tries to log in with incorrect password")
    public void userLoginBadPass(String username) {
        String password = gymResponseContext.getAuthContext().password();
        String incorrectPass = password.substring(4).concat("random");
        AuthContext incorrect = new AuthContext(
                username, incorrectPass
        );
        gymResponseContext.setAuthContext(incorrect);
        ResponseEntity<String> response = gymLoginHelper.login();
        gymResponseContext.setResponse(response);
    }

    @Then("the response contains a jwt token")
    public void responseHasJwtToken() {
        assertFalse(gymResponseContext.getToken().isBlank());
    }
}
