package com.gym.spring_core.data;

import java.util.List;

public record TrainerListRequest (
        List<String> trainerUsernameList
){
}
