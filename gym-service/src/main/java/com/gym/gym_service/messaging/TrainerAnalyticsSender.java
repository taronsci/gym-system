package com.gym.gym_service.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.TrainerHoursRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class TrainerAnalyticsSender {
    private final JmsTemplate jmsTemplate;

    private final String addHoursQueue;
    private final String deleteHoursQueue;
    private final String summaryQueryQueue;

    public TrainerAnalyticsSender(JmsTemplate jmsTemplate,
                                  @Value("${activemq.queue.trainer.analytics.add}") String addHoursQueue,
                                  @Value("${activemq.queue.trainer.analytics.delete}") String deleteHoursQueue,
                                  @Value("${activemq.queue.trainer.analytics.summary}") String summaryQueryQueue){
        this.jmsTemplate = jmsTemplate;
        this.addHoursQueue = addHoursQueue;
        this.deleteHoursQueue = deleteHoursQueue;
        this.summaryQueryQueue = summaryQueryQueue;
    }

    public void sendTrainerHours(TrainerHoursAddRequest request) {
        log.info("Sending message to add trainer hours: {}", request);
        jmsTemplate.convertAndSend(addHoursQueue, request);
    }

    public void sendDeleteTrainerHours(TrainerHoursDeleteRequest request) {
        log.info("Sending message to delete trainer hours: {}", request);
        jmsTemplate.convertAndSend(deleteHoursQueue, request);
    }

    public List<TrainingMonthlyDurationResponse> sendTrainerHoursQuery(TrainerHoursRequest request) throws JMSException, JsonProcessingException { //TrainerSummaryQuery-contains username and response queue
        if(jmsTemplate.getMessageConverter() == null){
            System.out.println("NULLLLLLLL");
        }

        log.info("Sending async query for trainer hours for username: {}", request.trainerUsername());
        Message reply = jmsTemplate.sendAndReceive(summaryQueryQueue, session ->
            jmsTemplate.getMessageConverter().toMessage(request, session)
        );

        if (reply != null) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            String json = ((TextMessage) reply).getText();
            List<TrainingMonthlyDurationResponse> a = mapper.readValue(
                    json, new TypeReference<>() {
                    }
            );
            log.info("Received list of size {}, {}", a.size(), a);

            return a;
        }
        log.info("ERRRRRRRROOOROROROROROR");

        throw new IllegalStateException("Unexpected reply type");
    }

}
