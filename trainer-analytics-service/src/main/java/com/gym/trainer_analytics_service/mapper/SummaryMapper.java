package com.gym.trainer_analytics_service.mapper;

import com.gym.dto.MonthDataResponse;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.YearDataResponse;
import com.gym.trainer_analytics_service.model.*;

import java.util.List;

public class SummaryMapper {

    public static TrainerTrainingSummary toTrainerTrainingSummary(TrainerHoursAddRequest trainerHoursAddRequest) {
        TrainerTrainingSummary summary = new TrainerTrainingSummary();

        summary.setTrainerUsername(trainerHoursAddRequest.trainerUsername());
        summary.setTrainerFirstName(trainerHoursAddRequest.trainerFirstName());
        summary.setTrainerLastName(trainerHoursAddRequest.trainerLastName());
        summary.setTrainerStatus(trainerHoursAddRequest.isActive());

        return summary;
    }

    private static MonthDataResponse toMonthDataResponse(MonthData monthData) {
        return new MonthDataResponse(monthData.getMonth(), monthData.getMinutes());
    }

    private static YearDataResponse toYearDataResponse(YearData yearData) {
        List<MonthDataResponse> months = yearData.getMonths().stream()
                .map(SummaryMapper::toMonthDataResponse)
                .toList();

        return new YearDataResponse(yearData.getYear(), months);
    }

    public static List<YearDataResponse> toYearDataResponseList(TrainerTrainingSummary summary) {
         return summary.getTrainingHours().stream()
                 .map(SummaryMapper::toYearDataResponse)
                 .toList();
    }
}
