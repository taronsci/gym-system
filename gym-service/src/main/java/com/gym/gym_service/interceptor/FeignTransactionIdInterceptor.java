package com.gym.gym_service.interceptor;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class FeignTransactionIdInterceptor implements RequestInterceptor {

    private static final String TRANSACTION_ID_HEADER = "X-Transaction-Id";

    @Override
    public void apply(RequestTemplate requestTemplate) {
        String transactionId = MDC.get("transactionId");

        Optional.ofNullable(transactionId).ifPresent(
                id -> requestTemplate.header(TRANSACTION_ID_HEADER, id));
    }
}
