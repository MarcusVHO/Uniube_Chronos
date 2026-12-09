package com.marcus.chronos.shared.exception.user;

public class InvalidUserStatusException extends RuntimeException {

    public InvalidUserStatusException(String message) {
        super(message);
    }
}
