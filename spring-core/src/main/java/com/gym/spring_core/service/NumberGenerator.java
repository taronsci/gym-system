package com.gym.spring_core.service;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Component
public class NumberGenerator {
    private final AtomicLong idCounter = new AtomicLong(0);
    private final AtomicLong trainingIdCounter = new AtomicLong(0);

    @Getter
    private final String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

//    public long generateId() {
//        return idCounter.incrementAndGet();
//    }
//
//    public long generateTrainingId() {
//        return trainingIdCounter.incrementAndGet();
//    }

    public String generatePassword() {
        int length = 10;

        Random r = new Random();

        return r.ints(length, 0, characters.length())
                .mapToObj(i -> String.valueOf(characters.charAt(i)))
                .collect(Collectors.joining());
    }
}
