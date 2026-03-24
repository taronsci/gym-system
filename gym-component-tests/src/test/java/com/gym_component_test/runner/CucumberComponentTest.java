package com.gym_component_test.runner;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

@Suite
@SelectClasspathResource("features/component")
@ConfigurationParameter(
        key = GLUE_PROPERTY_NAME,
        value = "com.gym_component_test, com.gym_service_integration_test.steps, com.analytics_integration_test.steps"
)
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty")
public class CucumberComponentTest {
}
