package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class TraineeService {

    private TraineeDAO traineeDAO;
    private NumberGenerator numberGenerator;

    @Autowired
    public TraineeService(TraineeDAO traineeDAO){
        this.traineeDAO = traineeDAO;
    }

    @Autowired
    public void setGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    public Long createTrainee(UserDTO userDTO){
        Trainee newTrainee = new Trainee();

        long id = numberGenerator.generateId();
        newTrainee.setUserId(id);
        newTrainee.setFirstName(userDTO.firstName());
        newTrainee.setLastName(userDTO.lastName());

        newTrainee.setPassword(numberGenerator.generatePassword());
        newTrainee.setDayOfBirth(userDTO.dayOfBirth());
        newTrainee.setAddress(userDTO.address());
        newTrainee.setActive(true);

        String username = calculateUsername(id, userDTO.firstName(),userDTO.lastName());

        newTrainee.setUsername(username);

        traineeDAO.addTrainee(newTrainee);
        return newTrainee.getUserId();
    }

    public boolean updateTrainee(Long userId, UserDTO userDTO) {
        Optional<Trainee> profile = selectTrainee(userId);
        if(profile.isEmpty())
            return false;

        Trainee tr = profile.get();

        if(userDTO.address() != null)
            tr.setAddress(userDTO.address());
        if(userDTO.lastName() != null)
            tr.setLastName(userDTO.lastName());
        if(userDTO.firstName() != null)
            tr.setFirstName(userDTO.firstName());

        tr.setUsername(calculateUsername(userId, tr.getFirstName(), tr.getLastName()));

        if(userDTO.isActive() != null)
            tr.setActive(userDTO.isActive());

        traineeDAO.updateTrainee(tr.getUserId(), tr);

        return true;
    }

    public Optional<String> deleteTrainee(Long userId) {
        Optional<Trainee> profile = selectTrainee(userId);
        if(profile.isEmpty())
            return Optional.empty();

        return Optional.of(traineeDAO.removeTrainee(userId).getUsername());
    }

    public Optional<String> getUsername(Long userId){
        Optional<Trainee> profile = selectTrainee(userId);
        return profile.map(User::getUsername);
    }

    public Optional<Trainee> selectTrainee(Long userId) {
        return traineeDAO.getTrainee(userId);
    }

    private String calculateUsername(Long userId, String firstName, String lastName){
        if(firstName == null) firstName = "";
        if(lastName == null) lastName = "";

        StringBuilder username = new StringBuilder();
        username.append(firstName);
        username.append(".");
        username.append(lastName);

        String baseUsername = username.toString();
        int i = 1;
        String finalUsername = username.toString();

        while(traineeDAO.getAllTrainees().values().stream()
                .anyMatch(t -> !(t.getUserId() == userId) && finalUsername.equals(t.getUsername()))) {
            username = new StringBuilder(baseUsername + i);
            i++;
        }
        return username.toString();
    }
}
