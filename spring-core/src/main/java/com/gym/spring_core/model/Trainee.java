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
        return String.format("%s with id %d. Address: %s Date of Birth: %s", super.toString(), userId, address, dayOfBirth);
    }
}
