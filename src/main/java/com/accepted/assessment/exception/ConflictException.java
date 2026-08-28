package com.accepted.assessment.exception;

/**
 * Thrown when a request conflicts with the current state of the resource
 * (e.g. creating an odds row whose natural key already exists).
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}