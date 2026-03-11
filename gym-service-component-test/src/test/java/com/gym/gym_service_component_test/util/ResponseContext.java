package com.gym.gym_service_component_test.util;

import com.gym.gym_service.auth.AuthContext;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
public class ResponseContext {
    private ResponseEntity<String> response;
    private AuthContext authContext;
    private String token;
}
