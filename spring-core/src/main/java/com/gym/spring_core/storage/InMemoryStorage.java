package com.gym.spring_core.storage;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class InMemoryStorage {
    private final Map<String, Map<String, Object>> storage = new HashMap<>();

    public InMemoryStorage() {
        storage.put("trainer", new HashMap<>());
        storage.put("trainee", new HashMap<>());
        storage.put("training", new HashMap<>());
    }

    public Map<String, Object> getNamespace(String namespace) {
        return storage.get(namespace);
    }
}
