package com.gym.gym_service.model;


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
    private LocalDate dateOfBirth;

    @Column
    private String address;

    @OneToMany(mappedBy = "trainee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Training> currentTrainings = new ArrayList<>();

    @ManyToMany(mappedBy = "trainees")
    private List<Trainer> trainers = new ArrayList<>();

    public Trainee addTrainer(Trainer trainer){
        if (!trainers.contains(trainer)) {
            trainers.add(trainer);
            trainer.getTrainees().add(this);
        }
        return this;
    }

    public void removeTrainer(Trainer trainer){
        trainers.remove(trainer);
        trainer.getTrainees().remove(this);
    }

    public void setTrainers(List<Trainer> newTrainers) {
        for (Trainer trainer : new ArrayList<>(trainers)) {
            removeTrainer(trainer);
        }

        for (Trainer trainer : newTrainers) {
            addTrainer(trainer);
        }
    }
}
