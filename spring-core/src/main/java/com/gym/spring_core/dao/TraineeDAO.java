//package com.gym.spring_core.dao;
//
//import com.gym.spring_core.model.Trainee;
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
//public class TraineeDAO {
//
//    private Map<Long, Trainee> traineeStorage;
//
//    @Autowired
//    public void setTraineeStorage(Map<Long, Trainee> storage) {
//        this.traineeStorage = storage;
//    }
//
//    public void addTrainee(Trainee user) {
//        traineeStorage.put(user.getUserId(), user);
//        log.info("Stored Trainee with id: {} username: {}", user.getUserId(), user.getUsername());
//    }
//
//    public Trainee removeTrainee(Long userId) {
//        Trainee tr = traineeStorage.remove(userId);
//        log.info("Removed Trainee from storage with id: {} username: {}", userId, tr.getUsername());
//        return tr;
//    }
//
//    public void updateTrainee(Long userId, Trainee user) {
//        log.info("Updated Trainee with id: {}", userId);
//    }
//
////    public void setTraining(Long userId, Training training) {
////        traineeStorage.get(userId).setCurrentTraining(training);
////        log.info("Set Training with id {} to Trainee with id: {}", training.getTrainingId(), userId);
////    }
//
//    public Optional<Trainee> getTrainee(Long userId) {
//        Optional<Trainee> tr = Optional.ofNullable(traineeStorage.get(userId));
//        log.info("Fetched Trainee from storage with id: {}", userId);
//        return tr;
//    }
//
//    public Map<Long, Trainee> getAllTrainees() {
//        Map<Long, Trainee> mp = Collections.unmodifiableMap(traineeStorage);
//        log.info("Fetched all Trainees from storage");
//        return mp;
//    }
//}
