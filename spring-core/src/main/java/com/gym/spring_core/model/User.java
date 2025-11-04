package com.gym.spring_core.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class User {
    String firstName;
    String lastName;
    String username;
    String password;
    @JsonProperty("isActive")
    boolean isActive;

    public String toString(){
        return "User " + username;
    }
}
