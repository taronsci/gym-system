package com.gym.trainer_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
@Table(name = "training_hours")
public class TrainingSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "training_year")
    private int year;

    @Column(nullable = false, name = "training_month")
    private int month;

    @Column(nullable = false, name = "training_minutes")
    private int minutes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trainer_id")
    private Trainer trainer;
}
