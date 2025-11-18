package com.gym.spring_core.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@Table(name = "training")
@Entity
public class Training {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long trainingId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "trainee_id", foreignKey = @ForeignKey(name = "fk_trainee"))
    private Trainee trainee;

    @ManyToOne(optional = false)
    @JoinColumn(name = "trainer_id", foreignKey = @ForeignKey(name = "fk_trainer"))
    private Trainer trainer;

    @Column(name = "training_name", nullable = false, length = 50)
    private String trainingName;

    @ManyToOne(optional = false)
    @JoinColumn(name = "training_type_id", nullable = false)
    private TrainingType trainingType;

    @Column(name = "training_date", nullable = false)
    private LocalDate trainingDate;

    @Column(name = "training_duration", nullable = false)
    private Short trainingDuration; // maybe Duration?

    public String toString() {
        return String.format("%s. TrainerId = %d, TraineeId = %d", trainingName, trainer.getUserId(), trainee.getUserId());
    }
}
