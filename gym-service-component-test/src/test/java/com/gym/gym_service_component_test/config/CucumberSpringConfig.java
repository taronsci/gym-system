package com.gym.gym_service_component_test.config;

import com.gym.gym_service.GymApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import jakarta.transaction.Transactional;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@CucumberContextConfiguration
@SpringBootTest(
        classes = GymApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "eureka.client.enabled=false",
                "eureka.client.fetch-registry=false",
                "spring.jpa.properties.hibernate.hbm2ddl.import_files="
        }
)
@Import({
        com.gym.gym_service_component_test.util.ResponseContext.class,
        com.gym.gym_service_component_test.util.LoginHelper.class
})
@Transactional
public class CucumberSpringConfig {
}
