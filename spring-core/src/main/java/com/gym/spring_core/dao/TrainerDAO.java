//package com.gym.spring_core.dao;
//
//import com.gym.spring_core.model.Trainee;
//import com.gym.spring_core.model.Trainer;
//import com.gym.spring_core.model.Training;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.util.Collections;
//import java.util.Map;
//import java.util.Optional;
//
//@Slf4j
//@Component
//public class TrainerDAO {
//
//    private Map<Long, Trainer> trainerStorage;
//
//    @Autowired
//    public void setTrainerStorage(Map<Long, Trainer> storage) {
//        this.trainerStorage = storage;
//    }
//
//    public void addTrainer(Trainer user) {
//        trainerStorage.put(user.getUserId(), user);
//        log.info("Stored Trainer with id: {} username: {}", user.getUserId(), user.getUsername());
//    }
//
//    public void updateTrainer(Long userId, Trainer user) {
//        log.info("Updated Trainer with id: {}", userId);
//    }
//
////    public void setTraining(Long userId, Training training) {
////        trainerStorage.get(userId).setCurrentTraining(training);
////        log.info("Set Training with id {} to Trainer with id: {}", training.getTrainingId(), userId);
////    }
//
//    public Optional<Trainer> getTrainer(Long userId) {
//        Optional<Trainer> tr = Optional.ofNullable(trainerStorage.get(userId));
//        log.info("Fetched Trainer from storage with id: {}", userId);
//        return tr;
//    }
//
//    public Map<Long, Trainer> getAllTrainers() {
//        Map<Long, Trainer> mp = Collections.unmodifiableMap(trainerStorage);
//        log.info("Fetched all Trainers from storage");
//        return mp;
//    }
//}
