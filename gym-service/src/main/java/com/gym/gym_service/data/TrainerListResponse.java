package com.gym.gym_service.data;

import java.util.List;

public record TrainerListResponse (
        List<TrainerResponse> trainerResponseList
){
}
