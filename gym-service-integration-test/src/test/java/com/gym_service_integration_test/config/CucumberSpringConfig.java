package com.gym_service_integration_test.config;

import com.gym.gym_service.GymApplication;
import com.shared_test.util.LoginHelper;
import com.shared_test.util.GymResponseContext;
import io.cucumber.spring.CucumberContextConfiguration;
import jakarta.transaction.Transactional;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@CucumberContextConfiguration
@SpringBootTest(
        classes = GymApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@Import({
        GymResponseContext.class,
        LoginHelper.class
})
@Transactional
@ActiveProfiles("test")
public class CucumberSpringConfig {
}
