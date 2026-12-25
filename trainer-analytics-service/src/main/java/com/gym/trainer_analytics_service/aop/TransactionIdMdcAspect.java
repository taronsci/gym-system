package com.gym.trainer_analytics_service.aop;


import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;


@Aspect
@Component
@Slf4j
public class TransactionIdMdcAspect {

    private static final String MDC_KEY = "transactionId";

    @Around("@annotation(AddTransactionId) && args(.., message)")
    public Object addTransactionIdToMdc(ProceedingJoinPoint pjp, Message<?> message) throws Throwable {
        String txId = message.getHeaders().get(MDC_KEY, String.class);

        if (txId != null) {
            MDC.put(MDC_KEY, txId);
        }

        try {
            return pjp.proceed();
        } finally {
            if (txId != null) {
                MDC.remove(MDC_KEY);
            }
        }
    }
}
