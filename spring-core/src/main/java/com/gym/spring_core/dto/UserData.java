package com.gym.spring_core.dto;

public record UserData(
    Long userId,

    String firstName,
    String lastName,

    Boolean isActive
){}
