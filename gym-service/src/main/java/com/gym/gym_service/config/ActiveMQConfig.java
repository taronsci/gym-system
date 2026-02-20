package com.gym.gym_service.config;

import jakarta.jms.ConnectionFactory;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.RedeliveryPolicy;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.connection.CachingConnectionFactory;

@Configuration
@EnableConfigurationProperties({SpringActiveMqProperties.class, ActiveMqProperties.class})
public class ActiveMQConfig {

    private JmsProperties jmsProperties;
    private SpringActiveMqProperties springActiveMqProperties;

    public ActiveMQConfig(JmsProperties jmsProperties,
                          SpringActiveMqProperties springActiveMqProperties) {
        this.jmsProperties = jmsProperties;
        this.springActiveMqProperties = springActiveMqProperties;
    }

    @Bean
    public ConnectionFactory connectionFactory() {
        ActiveMQConnectionFactory amq = new ActiveMQConnectionFactory(springActiveMqProperties.brokerUrl());

        RedeliveryPolicy policy = new RedeliveryPolicy();
        policy.setMaximumRedeliveries(jmsProperties.maximumRedeliveries());
        policy.setInitialRedeliveryDelay(jmsProperties.initialDelay());
        policy.setBackOffMultiplier(jmsProperties.backoffMultiplier());

        amq.setRedeliveryPolicy(policy);

        CachingConnectionFactory factory = new CachingConnectionFactory(amq);
        factory.setSessionCacheSize(100);

        return factory;
    }
}
