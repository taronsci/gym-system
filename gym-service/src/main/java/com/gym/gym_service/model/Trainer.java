package com.gym.gym_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Table(name = "trainer")
@PrimaryKeyJoinColumn(name = "id")
@Entity
public class Trainer extends User {

    @OneToMany(mappedBy = "trainer")
    private List<Training> currentTrainings = new ArrayList<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "training_type_id", nullable = false)
    private TrainingType trainingType;

    @ManyToMany(cascade = CascadeType.MERGE)
    @JoinTable(name = "trainer_trainee",
            joinColumns = @JoinColumn(name = "trainer_id"),
            inverseJoinColumns = @JoinColumn(name = "trainee_id"))
    private List<Trainee> trainees = new ArrayList<>();
}
