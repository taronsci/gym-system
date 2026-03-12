package com.gym_component_test.config;


import com.gym.gym_service.GymApplication;
import com.gym.trainer_analytics_service.TrainerAnalyticsServiceApplication;
import com.gym_component_test.util.SummaryScenarioContext;
import com.gym_component_test.util.TrainingContext;
import com.gym_service_integration_test.util.LoginHelper;
import com.gym_service_integration_test.util.ResponseContext;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;


@CucumberContextConfiguration
@SpringBootTest(
        classes = {
                GymApplication.class,
                TrainerAnalyticsServiceApplication.class
        },
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@Import({
        ResponseContext.class,
        LoginHelper.class,
        TrainingContext.class,
        SummaryScenarioContext.class,
})
@ActiveProfiles("component")
public class CucumberComponentSpringConfig {
}
