package com.gym.trainer_analytics_service.messaging;

import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.TrainerHoursRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.trainer_analytics_service.service.TrainerService;
import jakarta.jms.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class TrainerAnalyticsReceiver {

    private final TrainerService trainerService;
    private final JmsTemplate jmsTemplate;

    public TrainerAnalyticsReceiver(TrainerService trainerService,
                                    JmsTemplate jmsTemplate) {
        this.trainerService = trainerService;
        this.jmsTemplate = jmsTemplate;
    }

    @JmsListener(destination = "${activemq.queue.trainer.analytics.add}")
    public void receiveTrainerHours(TrainerHoursAddRequest trainerHoursAddRequest){
        log.info("Incoming message: trainer-analytics.add.queue");
        trainerService.addTrainerSummary(trainerHoursAddRequest);
        log.info("Processed message: trainer hours added");
    }

    @JmsListener(destination = "${activemq.queue.trainer.analytics.delete}")
    public void receiveDeleteRequest(TrainerHoursDeleteRequest trainerHoursDeleteRequest) {
        log.info("Incoming message: trainer-analytics-delete.queue");
        trainerService.deleteTrainerSummary(trainerHoursDeleteRequest);
        log.info("Processed message: trainer hours deleted");
    }

    @JmsListener(destination = "${activemq.queue.trainer.analytics.summary}")
    public void handleQuery(Message requestMessage, Session session) throws JMSException {
        if(jmsTemplate.getMessageConverter() == null){
            System.out.println("NULLLLLLLL");
        }
        TrainerHoursRequest request = (TrainerHoursRequest) jmsTemplate.getMessageConverter().fromMessage(requestMessage);
        String username = request.trainerUsername();
        log.info("Incoming query message for username={}", username);

        List<TrainingMonthlyDurationResponse> result = trainerService.getTrainerSummary(username);
        System.out.println("Received-1 username="+ username);

        Destination replyTo = requestMessage.getJMSReplyTo();
        System.out.println("Received-2 replyTo="+ replyTo);
        if (replyTo != null) {
            jmsTemplate.convertAndSend(replyTo, result);
            log.info("Sent reply to {}", replyTo);
        } else {
            log.warn("No JMSReplyTo found, cannot send reply");
        }

        System.out.println("Received-3 "+ result.get(0).toString());
    }
}
