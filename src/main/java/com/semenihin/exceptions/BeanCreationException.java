package com.semenihin.exceptions;

public class BeanCreationException extends RuntimeException {
    public BeanCreationException(String message) {
        super(message);
    }

    public BeanCreationException(IllegalAccessException e) {
    }
}
