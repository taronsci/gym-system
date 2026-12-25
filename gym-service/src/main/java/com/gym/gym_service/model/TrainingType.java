package com.gym.gym_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

@Setter
@Getter
@Table(name = "training_type")
@Entity
public class TrainingType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "training_type_name", nullable = false, columnDefinition = "Specialization")
    @JdbcType(PostgreSQLEnumJdbcType.class)
    private Specialization trainingName;
}
