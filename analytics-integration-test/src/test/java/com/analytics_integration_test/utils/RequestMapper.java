package com.analytics_integration_test.utils;

import com.gym.dto.TrainerHoursAddRequest;
import com.gym.dto.TrainerHoursDeleteRequest;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class RequestMapper {

    public static TrainerHoursAddRequest toAddRequest(Map<String, String> fields) {
        return new TrainerHoursAddRequest(
                fields.get("trainerUsername"),
                fields.get("trainerFirstName"),
                fields.get("trainerLastName"),
                parseBoolean(fields.get("isActive")),
                parseLDT(fields.get("trainingDate")),
                parseDuration(fields.get("duration"))
        );
    }

    public static TrainerHoursDeleteRequest toDeleteRequest(Map<String, String> fields) {
        return new TrainerHoursDeleteRequest(
                fields.get("trainerUsername"),
                parseLDT(fields.get("trainingDate")),
                parseDuration(fields.get("duration"))
        );
    }

    public static LocalDateTime parseLDT(String key){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        try {
            return LocalDateTime.parse(key, formatter);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid training date format (expected yyyy-MM-dd HH:mm)", e);
        }
    }

    public static int parseDuration(String key){
        try {
            return Integer.parseInt(key);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid training duration format (expected int)", e);
        }
    }

    public static boolean parseBoolean(String key){
        if (!"true".equalsIgnoreCase(key) && !"false".equalsIgnoreCase(key)) {
            throw new IllegalArgumentException("Invalid boolean");
        }
        return Boolean.parseBoolean(key);
    }
}
