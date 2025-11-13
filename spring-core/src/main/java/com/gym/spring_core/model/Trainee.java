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

    @OneToMany(mappedBy = "trainee", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Training> currentTrainings = new ArrayList<>();

    @ManyToMany(mappedBy = "trainees")
    private List<Trainer> trainers = new ArrayList<>();

    public String toString() {
        return super.toString() + " with id " + getUserId() + ". Address: " + address + "Date of Birth: " + dayOfBirth;
    }
}
