package com.gym.gym_service.data;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record TrainerListRequest(
        @Schema(
                description = "Usernames of the trainers",
                example = "[\"Eva.Wilson\", \"Frank.Taylor\", \"David.Miller\"]"
        )
        List<String> trainerUsernameList
) {
}
