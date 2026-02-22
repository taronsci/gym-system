package com.gym.trainer_analytics_service.model;


import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document
@CompoundIndexes({
        @CompoundIndex(
                name = "first-last_name_idx",
                def = "{\"trainerFirstName\" : 1, \"trainerLastName\": 1}"
        )
})
@Getter
@Setter
public class TrainerTrainingSummary {
    @Id
    private String id;

    private String trainerUsername;

    private String trainerFirstName;

    private String trainerLastName;

    private Boolean trainerStatus;

    @Valid
    private List<YearData> trainingHours = new ArrayList<>();
}
