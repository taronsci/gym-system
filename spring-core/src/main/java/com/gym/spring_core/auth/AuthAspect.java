package com.gym.spring_core.auth;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuthAspect {

    private AuthValidator authValidator;

    public AuthAspect(AuthValidator authValidator) {
        this.authValidator = authValidator;
    }

    @Before("@annotation(com.gym.spring_core.auth.RequiresAuth) && args(.., authContext)")
    public void validateBefore(AuthContext authContext) {
        authValidator.validate(authContext);
    }

}
