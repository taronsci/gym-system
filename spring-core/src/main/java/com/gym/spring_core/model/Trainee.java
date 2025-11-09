package com.gym.spring_core.model;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class Trainee extends User {
    LocalDate dayOfBirth;
    String address;
    long userId;

    Training currentTraining;

    public String toString() {
        return super.toString() + " with id " + userId + ". Address: " + address + "Date of Birth: " + dayOfBirth;
    }
}
