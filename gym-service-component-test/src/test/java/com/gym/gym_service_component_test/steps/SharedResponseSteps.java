package com.gym.gym_service_component_test.steps;

import com.gym.gym_service.auth.AuthContext;
import com.gym.gym_service_component_test.util.ResponseContext;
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
import com.gym.gym_service_component_test.util.LoginHelper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;

import java.time.LocalDate;
import java.util.Optional;


@Slf4j
@Getter
public class SharedResponseSteps {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private ResponseContext responseContext;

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
    LoginHelper loginHelper;

    @Then("the response status should be {int}")
    public void verifyStatus(int status) {
        Assertions.assertEquals(status, responseContext.getResponse().getStatusCode().value(),
                "Expected HTTP status " + status + " but got " +
                        responseContext.getResponse().getStatusCode().value());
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
        responseContext.setAuthContext(auth);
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
        responseContext.setAuthContext(auth);
    }

    @Given("the user {string} is authenticated")
    public void isAuthenticated(String username) {
        loginHelper.login();
    }

    @Given("the user {string} is not authenticated")
    public void isNotAuthenticated(String username) {
        responseContext.setToken(null);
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

}
