package com.gym.trainer_analytics_service.mapper;

import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainingMonthlyDurationResponse;
import com.gym.trainer_analytics_service.model.Trainer;
import com.gym.trainer_analytics_service.model.TrainingSummary;

import java.util.List;

public class SummaryMapper {

    public static Trainer toTrainer(TrainerHoursAddRequest trainerHoursAddRequest) {
        Trainer trainer = new Trainer();

        trainer.setTrainerUsername(trainerHoursAddRequest.trainerUsername());
        trainer.setTrainerFirstName(trainerHoursAddRequest.trainerFirstName());
        trainer.setTrainerLastName(trainerHoursAddRequest.trainerLastName());
        trainer.setTrainerStatus(trainerHoursAddRequest.isActive());

        return trainer;
    }

    public static TrainingSummary toTrainingHours(int year, int month, int duration, Trainer trainer) {
        TrainingSummary trainingHours = new TrainingSummary();

        trainingHours.setYear(year);
        trainingHours.setMonth(month);
        trainingHours.setMinutes(duration);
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
