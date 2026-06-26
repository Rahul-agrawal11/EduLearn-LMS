package com.edulearn.authservice.exception.custom;

public class PasswordMismatchException extends RuntimeException{

    public PasswordMismatchException(String message) {
        super(message);
    }
}
