package com.gym.trainer_analytics_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gym.trainer_analytics_service.aop.TransactionIdMdcInterceptor;
import jakarta.jms.ConnectionFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.Advisor;
import org.springframework.aop.aspectj.AspectJExpressionPointcut;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;
import org.springframework.transaction.PlatformTransactionManager;

@Slf4j
@EnableJms
@Configuration
public class JmsConfig {

    private final TransactionIdMdcInterceptor interceptor;

    public JmsConfig(TransactionIdMdcInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    @Bean
    public MappingJackson2MessageConverter jacksonJmsMessageConverter() {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        converter.setObjectMapper(mapper);
        return converter;
    }

    @Bean
    public DefaultJmsListenerContainerFactory jmsListenerContainerFactory(ConnectionFactory connectionFactory,
                                                                          PlatformTransactionManager jmsTransactionManager,
                                                                          MessageConverter converter) {
        DefaultJmsListenerContainerFactory factory =
                new DefaultJmsListenerContainerFactory();

        factory.setMessageConverter(converter);
        factory.setConnectionFactory(connectionFactory);
        factory.setTransactionManager(jmsTransactionManager);
        factory.setSessionTransacted(true);
        factory.setConcurrency("1-5");

        factory.setErrorHandler(t ->
            log.error("Error: Handling error in listener. Sending to default DLQ", t)
        );

        return factory;
    }

    @Bean
    public Advisor transacionIdAdvisor(){
        AspectJExpressionPointcut pointcut = new AspectJExpressionPointcut();
        pointcut.setExpression("@annotation(com.gym.trainer_analytics_service.aop.AddTransactionId)");
        return new DefaultPointcutAdvisor(pointcut, interceptor);
    }

}
