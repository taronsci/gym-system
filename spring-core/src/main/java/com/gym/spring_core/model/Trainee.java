package com.gym.spring_core.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Table(name = "trainee")
@PrimaryKeyJoinColumn(name = "id")
@Entity
public class Trainee extends User {

    @Column(name = "date_of_birth")
    private LocalDate dayOfBirth;

    @Column
    private String address;

    @OneToMany(mappedBy = "trainee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Training> currentTrainings = new ArrayList<>();

    @ManyToMany(mappedBy = "trainees")
    private List<Trainer> trainers = new ArrayList<>();

    public String toString() {
        return String.format("%s with id %d. Address: %s Date of Birth: %s", super.toString(), getUserId(), address, dayOfBirth);
    }
}
