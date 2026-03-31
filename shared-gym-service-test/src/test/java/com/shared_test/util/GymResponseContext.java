package com.shared_test.util;

import com.gym.gym_service.auth.AuthContext;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
public class GymResponseContext {
    private ResponseEntity<String> response;
    private AuthContext authContext;
    private String token;
}
