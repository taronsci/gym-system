package com.gym.trainer_analytics_service.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class YearData {

    @Positive
    private int year;

    @Size(max = 12)
    @Valid
    private List<MonthData> months = new ArrayList<>();
}
