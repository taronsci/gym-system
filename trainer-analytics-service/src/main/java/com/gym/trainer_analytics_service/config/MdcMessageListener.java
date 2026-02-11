package com.gym.trainer_analytics_service.config;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import org.slf4j.MDC;

public class MdcMessageListener implements MessageListener {

    private final MessageListener delegate;

    public MdcMessageListener(MessageListener delegate) {
        this.delegate = delegate;
    }

    //maybe will work
    @Override
    public void onMessage(Message message) {
        try {
            System.out.println("adding ID");
            String txId = message.getStringProperty("transactionId");

            if (txId != null) {
                MDC.put("transactionId", txId);
            }

            delegate.onMessage(message);

        } catch (JMSException e) {
            throw new RuntimeException(e);
        } finally {
            MDC.clear();
        }
    }
}
