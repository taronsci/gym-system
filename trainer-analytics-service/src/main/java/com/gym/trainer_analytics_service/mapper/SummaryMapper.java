package com.gym.trainer_analytics_service.mapper;

import com.gym.dto.TrainerHoursRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.trainer_analytics_service.model.Trainer;
import com.gym.trainer_analytics_service.model.TrainingSummary;

import java.util.List;

public class SummaryMapper {

    public static Trainer toTrainer(TrainerHoursRequest trainerHoursRequest) {
        Trainer trainer = new Trainer();

        trainer.setTrainerUsername(trainerHoursRequest.trainerUsername());
        trainer.setTrainerFirstName(trainerHoursRequest.trainerFirstName());
        trainer.setTrainerLastName(trainerHoursRequest.trainerLastName());
        trainer.setTrainerStatus(trainerHoursRequest.isActive());

        return trainer;
    }

    public static TrainingSummary toTrainingHours(TrainerHoursRequest trainerHoursRequest, Trainer trainer) {
        TrainingSummary trainingHours = new TrainingSummary();

        trainingHours.setYear(trainerHoursRequest.trainingDate().getYear());
        trainingHours.setMonth(trainerHoursRequest.trainingDate().getMonthValue());
        trainingHours.setMinutes(trainerHoursRequest.trainingDuration());
        trainingHours.setTrainer(trainer);

        return trainingHours;
    }

    private static TrainingMonthlyDurationResponse toTrainingMonthlyDuration(TrainingSummary summary) {
        return new TrainingMonthlyDurationResponse(
                summary.getYear(),
                summary.getMonth(),
                summary.getMinutes()
        );
    }

    public static List<TrainingMonthlyDurationResponse> toTrainingMonthlyDurationList(List<TrainingSummary> summary) {
        return summary.stream()
                .map(SummaryMapper::toTrainingMonthlyDuration)
                .toList();
    }
}
