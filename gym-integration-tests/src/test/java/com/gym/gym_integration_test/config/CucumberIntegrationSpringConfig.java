package com.gym.gym_integration_test.config;


import com.gym.eureka_server.EurekaServerApplication;
import com.gym.gym_service.GymApplication;
import com.gym.trainer_analytics_service.TrainerAnalyticsServiceApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;


@CucumberContextConfiguration
@SpringBootTest(
        classes = {
                EurekaServerApplication.class,
                GymApplication.class,
                TrainerAnalyticsServiceApplication.class
        },
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.jpa.properties.hibernate.hbm2ddl.import_files=",
        }
)
@Import({
        com.gym.gym_service_component_test.util.ResponseContext.class,
        com.gym.gym_service_component_test.util.LoginHelper.class,
        com.gym.gym_integration_test.util.TrainingContext.class,
        com.gym.gym_integration_test.util.SummaryScenarioContext.class,
})
@ActiveProfiles("integration")
public class CucumberIntegrationSpringConfig {
}
