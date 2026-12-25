package com.gym.gym_service.exception;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Authentication failed");
    }
    public InvalidCredentialsException(String e){
        super(e);
    }
}
