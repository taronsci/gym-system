package com.gym_component_test.util;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Getter
@Setter
@Component
public class TrainingContext {
    private UUID trainingUuid;
}
