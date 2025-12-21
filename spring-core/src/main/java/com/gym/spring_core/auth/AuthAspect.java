package com.gym.spring_core.auth;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class AuthAspect {

    private AuthValidator authValidator;

    public AuthAspect(AuthValidator authValidator) {
        this.authValidator = authValidator;
    }

    @Before("@annotation(com.gym.spring_core.auth.RequiresAuth) && args(.., authContext)")
    public void validateBefore(JoinPoint joinPoint, AuthContext authContext) {
        log.debug(
                "RequiresAuth aspect before method {} userUsername={}",
                joinPoint.getSignature().toShortString(),
                authContext.username()
        );
        authValidator.validate(authContext);
    }

}
