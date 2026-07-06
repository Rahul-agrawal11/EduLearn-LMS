package com.edulearn.lessonservice.exception.custom;

public class InvalidLessonOrderException extends RuntimeException {

    public InvalidLessonOrderException(String message) {
        super(message);
    }
}
