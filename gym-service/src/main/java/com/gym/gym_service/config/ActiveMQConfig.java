package com.gym.gym_service.config;

import org.apache.activemq.RedeliveryPolicy;
import org.springframework.boot.autoconfigure.jms.activemq.ActiveMQConnectionFactoryCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({ActiveMqProperties.class})
public class ActiveMQConfig {

    @Bean
    public ActiveMQConnectionFactoryCustomizer redeliveryCustomizer(JmsProperties props) {

        return factory -> {
            RedeliveryPolicy policy = new RedeliveryPolicy();
            policy.setMaximumRedeliveries(props.maximumRedeliveries());
            policy.setInitialRedeliveryDelay(props.initialDelay());
            policy.setBackOffMultiplier(props.backoffMultiplier());
            policy.setUseExponentialBackOff(true);

            factory.setRedeliveryPolicy(policy);
        };
    }
}
