package com.gym.gym_service.repository;

import com.gym.gym_service.model.Specialization;
import com.gym.gym_service.model.Training;
import com.gym.gym_service.model.TrainingStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class TrainingDAO {

    private final EntityManager entityManager;

    public TrainingDAO(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public List<Training> findTrainerTrainings(String username,
                                               LocalDateTime fromDate,
                                               LocalDateTime toDate,
                                               String traineeName) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> root = cq.from(Training.class);

        Set<Predicate> predicates = new HashSet<>(5);
        predicates.add(cb.equal(root.get("trainer").get("username"), username));

        predicates.add(cb.equal(root.get("status"), TrainingStatus.CONFIRMED));

        Optional.ofNullable(fromDate)
                .ifPresent(date ->
                        predicates.add(
                                cb.greaterThanOrEqualTo(root.get("trainingDate"), date)
                        )
                );

        Optional.ofNullable(toDate)
                .ifPresent(date ->
                        predicates.add(
                                cb.lessThanOrEqualTo(root.get("trainingDate"), date)
                        )
                );

        Optional.ofNullable(traineeName)
                .ifPresent(name ->
                        predicates.add(
                                cb.equal(root.get("trainee").get("username"), name)
                        )
                );

        cq.where(cb.and(predicates.toArray(new Predicate[0])));
        return entityManager.createQuery(cq).getResultList();
    }

    public List<Training> findTraineeTrainings(String username,
                                               LocalDateTime fromDate,
                                               LocalDateTime toDate,
                                               String trainerName,
                                               Specialization trainingTypeName) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> root = cq.from(Training.class);

        Set<Predicate> predicates = new HashSet<>(5);
        predicates.add(cb.equal(root.get("trainee").get("username"), username));

        predicates.add(cb.equal(root.get("status"), TrainingStatus.CONFIRMED));

        Optional.ofNullable(fromDate)
                .ifPresent(date ->
                        predicates.add(
                                cb.greaterThanOrEqualTo(root.get("trainingDate"), date)
                        )
                );

        Optional.ofNullable(toDate)
                .ifPresent(date ->
                        predicates.add(
                                cb.lessThanOrEqualTo(root.get("trainingDate"), date)
                        )
                );

        Optional.ofNullable(trainerName)
                .ifPresent(name ->
                        predicates.add(
                                cb.equal(root.get("trainer").get("username"), name)
                        )
                );

        Optional.ofNullable(trainingTypeName)
                .ifPresent(ttName ->
                        predicates.add(
                                cb.equal(root.get("trainingType").get("trainingName"), ttName)
                        )
                );

        cq.where(cb.and(predicates.toArray(new Predicate[0])));
        return entityManager.createQuery(cq).getResultList();
    }
}
