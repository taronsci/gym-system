package com.gym.spring_core.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.function.Function;
import java.util.function.Supplier;

@Slf4j
@Component
public class UsernameGenerator {

    public <T> String calculateUsername(Long userId, String firstName, String lastName, Supplier<Collection<T>> allUsers, Function<T, Long> getUserId, Function<T, String> getUsername) {
        log.debug("Calculating username of trainee with id = {} first name = {} last name = {}", userId, firstName, lastName);

        if(firstName == null) {
            throw new IllegalArgumentException("First name shouldn't be null for username calculation");
        }if(lastName == null) {
            throw new IllegalArgumentException("Last name shouldn't be null for username calculation");
        }

        String baseUsername = String.join(".", firstName, lastName);
        String username = baseUsername;
        int i = 1;

        boolean exists = false;
        while (!exists) {

            for (T existing : allUsers.get()) {
                if(!getUserId.apply(existing).equals(userId) && getUsername.apply(existing).equals(username)){
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                break;
            }

            username = baseUsername + i;
            i++;
        }

        log.debug("Calculated username of trainee with id = {} first name = {} last name = {} is {}", userId,firstName, lastName, username);

        return username;
    }
}
