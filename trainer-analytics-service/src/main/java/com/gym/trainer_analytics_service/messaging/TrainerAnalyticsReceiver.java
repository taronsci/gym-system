package com.gym.trainer_analytics_service.messaging;

import com.gym.dto.*;
import com.gym.trainer_analytics_service.aop.AddTransactionId;
import com.gym.trainer_analytics_service.service.TrainerService;
import jakarta.jms.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.lang.IllegalStateException;
import java.util.List;
import java.util.Map;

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
    @AddTransactionId
    public void receiveTrainerHours(@Payload TrainerHoursAddRequest trainerHoursAddRequest,
                                    @Headers Map<String, Object> headers) {
        log.info("Incoming message: trainer-analytics.add.queue");
        trainerService.addTrainerSummary(trainerHoursAddRequest);
        log.info("Processed message: trainer hours added");
    }

    @JmsListener(destination = "${activemq.queue.trainer.analytics.delete}")
    @AddTransactionId
    public void receiveDeleteRequest(@Payload TrainerHoursDeleteRequest trainerHoursDeleteRequest,
                                     @Headers Map<String, Object> headers) {
        log.info("Incoming message: trainer-analytics-delete.queue");
        try {
            trainerService.deleteTrainerSummary(trainerHoursDeleteRequest);
        } catch (IllegalStateException e) {
            log.info("Processed message: Illegal state");
            throw e;
        }
        log.info("Processed message: trainer hours deleted");
    }

    @JmsListener(destination = "${activemq.queue.trainer.analytics.summary}")
    @AddTransactionId
    public TrainerAnalyticsResponse handleQuery(@Payload TrainerHoursRequest request,
                                                @Headers Map<String, Object> headers) {
        log.info("Incoming message: trainer-analytics-summary.queue");
        String username = request.trainerUsername();

        try {
            List<TrainingMonthlyDurationResponse> result = trainerService.getTrainerSummary(username);

            log.info("Processed message: Returning success response {}", result);
            return success(result);
        } catch (EntityNotFoundException e) {
            log.info("Processed message: Returning failure response", e);
            return notFoundError(e.getMessage());
        }
    }

    private TrainerAnalyticsResponse notFoundError(String msg) {
        log.info("Creating not found response");
        return new TrainerAnalyticsResponse(
                false,
                null,
                "TRAINER NOT FOUND",
                msg
        );
    }

    private TrainerAnalyticsResponse success(List<TrainingMonthlyDurationResponse> list) {
        log.info("Creating success response");
        return new TrainerAnalyticsResponse(
                true,
                list,
                null,
                null
        );
    }

}
