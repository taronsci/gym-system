package com.gym.dto;

import java.util.List;

public record YearDataResponse (
        int year,
        List<MonthDataResponse> months
){}
