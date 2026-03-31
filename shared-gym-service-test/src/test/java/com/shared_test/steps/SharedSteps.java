package com.shared_test.steps;

import com.gym.gym_service.auth.AuthContext;
import com.gym.gym_service.data.TraineeData;
import com.gym.gym_service.data.TrainerData;
import com.gym.gym_service.data.UserData;
import com.gym.gym_service.model.Specialization;
import com.gym.gym_service.model.Trainee;
import com.gym.gym_service.model.Trainer;
import com.gym.gym_service.model.TrainingType;
import com.gym.gym_service.repository.TraineeRepository;
import com.gym.gym_service.repository.TrainerRepository;
import com.gym.gym_service.repository.TrainingTypeRepository;
import com.gym.gym_service.service.TraineeService;
import com.gym.gym_service.service.TrainerService;
import com.shared_test.util.LoginHelper;
import com.shared_test.util.GymResponseContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
@Getter
public class SharedSteps {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private GymResponseContext gymResponseContext;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TrainingTypeRepository trainingTypeRepository;

    @Autowired
    private TraineeService traineeService;

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private LoginHelper loginHelper;

    @Then("the response status should be {int}")
    public void verifyStatus(int status) {
        Assertions.assertEquals(status, gymResponseContext.getResponse().getStatusCode().value(),
                "Expected HTTP status " + status + " but got " +
                        gymResponseContext.getResponse().getStatusCode().value());
    }

    @Given("a trainee with username {string} exists")
    public void traineeExists(String username) {
        String[] id = username.split("\\.");
        TraineeData td = new TraineeData(
                new UserData(
                        id[0],
                        id[1],
                        true
                ),
                LocalDate.of(1990, 1, 1),
                "123 Street"
        );

        AuthContext auth = traineeService.createTrainee(td);
        gymResponseContext.setAuthContext(auth);
    }

    @Given("a trainer with username {string} exists")
    public void trainerExists(String username) {
        String[] id = username.split("\\.");
        TrainerData td = new TrainerData(
                new UserData(
                        id[0],
                        id[1],
                        true
                ),
                Specialization.GENERAL
        );

        trainingTypeRepository.findByTrainingName(Specialization.GENERAL).orElseGet(() -> {
                    TrainingType tt = new TrainingType();
                    tt.setTrainingName(Specialization.GENERAL);
                    return trainingTypeRepository.save(tt);
                }
        );

        AuthContext auth = trainerService.createTrainer(td);
        gymResponseContext.setAuthContext(auth);
    }

    @Given("the user {string} is authenticated")
    public void isAuthenticated(String username) {
        loginHelper.login();
    }

    @Given("the user {string} is not authenticated")
    public void isNotAuthenticated(String username) {
        gymResponseContext.setToken(null);
    }

    @Given("a trainer with username {string} does not exist")
    public void trainerExistsNot(String username) {
        Optional<Trainer> t = trainerRepository.findByUsername(username);
        t.ifPresent(trainer -> trainerRepository.delete(trainer));
    }

    @Given("a trainee with username {string} does not exist")
    public void traineeExistsNot(String username) {
        Optional<Trainee> t = traineeRepository.findByUsername(username);
        t.ifPresent(trainer -> traineeRepository.delete(trainer));
    }

    @Then("the response should have no body")
    public void responseShouldHaveNoBody() {
        ResponseEntity<String> response = gymResponseContext.getResponse();
        assertTrue(response.getBody() == null || response.getBody().isEmpty(),
                "Expected no body for 204 response");
    }
}
