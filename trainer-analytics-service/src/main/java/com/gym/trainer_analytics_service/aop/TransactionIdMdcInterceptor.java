package com.gym.trainer_analytics_service.aop;

import jakarta.jms.Message;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TransactionIdMdcInterceptor implements MethodInterceptor {

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        Object[] args = invocation.getArguments();
        String idProperty = "transactionId";
        String txId = null;

        for (Object arg : args) {
            if (arg instanceof Map<?, ?> headers) {
                Object headerTxId = headers.get(idProperty);
                if (headerTxId instanceof String) {
                    txId = (String) headerTxId;
                }
            }
        }

        if (txId != null) {
            MDC.put(idProperty, txId);
        }

        try {
            return invocation.proceed();
        } finally {
            MDC.remove(idProperty);
        }
    }
}
