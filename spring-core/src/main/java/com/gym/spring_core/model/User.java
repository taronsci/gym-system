package com.gym.spring_core.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {
    String firstName;
    String lastName;
    String username;
    String password;
    boolean isActive;
}
