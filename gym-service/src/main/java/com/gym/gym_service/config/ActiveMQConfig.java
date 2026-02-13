package com.gym.gym_service.config;

import jakarta.jms.ConnectionFactory;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.RedeliveryPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.connection.CachingConnectionFactory;

@Configuration
public class ActiveMQConfig {

    @Bean
    public ConnectionFactory connectionFactory(@Value("${spring.activemq.broker-url}") String brokerUrl,
                                               @Value("${jms.redelivery.maximum-redeliveries}") int maxRedeliveries,
                                               @Value("${jms.redelivery.initial-delay}") long initialDelay,
                                               @Value("${jms.redelivery.backoff-multiplier}") double backoffMultiplier) {
        ActiveMQConnectionFactory amq = new ActiveMQConnectionFactory(brokerUrl);

        RedeliveryPolicy policy = new RedeliveryPolicy();
        policy.setMaximumRedeliveries(maxRedeliveries);
        policy.setInitialRedeliveryDelay(initialDelay);
        policy.setBackOffMultiplier(backoffMultiplier);

        amq.setRedeliveryPolicy(policy);

        CachingConnectionFactory factory = new CachingConnectionFactory(amq);
        factory.setSessionCacheSize(100);

        return factory;
    }
}
