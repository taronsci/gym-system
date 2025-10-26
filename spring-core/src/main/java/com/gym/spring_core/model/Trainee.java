package com.gym.spring_core.model;


import java.time.LocalDate;

public class Trainee extends User{
    LocalDate dayOfBirth;
    String address;
    int userId;

    Training currentTraining;
}
