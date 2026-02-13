package com.gym.gym_service.messaging;


import jakarta.jms.JMSException;
import jakarta.jms.Message;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.jms.core.MessagePostProcessor;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TransactionIdPostProcessor implements MessagePostProcessor {

    @Override
    public Message postProcessMessage(Message message) throws JMSException {
        String txId = MDC.get("transactionId");
        log.info("Adding transaction ID={} to message", txId);
        if (txId != null) {
            message.setStringProperty("transactionId", txId);
        }
        return message;
    }
}
