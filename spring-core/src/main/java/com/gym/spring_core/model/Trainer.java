package com.gym.spring_core.model;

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

    @ManyToMany
    @JoinTable(name = "trainer_trainee",
            joinColumns = @JoinColumn(name = "trainer_id"),
            inverseJoinColumns = @JoinColumn(name = "trainee_id"))
    private List<Trainee> trainees = new ArrayList<>();

    public String toString() {
        return String.format("%s with id %d. Specialization: %s", super.toString(), getUserId(), trainingType.getTrainingName());
    }
}
