package com.gym.spring_core.data;

import java.util.List;

public record TrainerListResponse (
        List<TrainerResponse> trainerResponseList
){
}
