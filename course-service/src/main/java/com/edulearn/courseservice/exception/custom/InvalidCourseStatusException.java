package com.edulearn.courseservice.exception.custom;

public class InvalidCourseStatusException extends RuntimeException{

    public InvalidCourseStatusException(String message) {
        super(message);
    }
}
