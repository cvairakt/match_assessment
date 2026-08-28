package com.accepted.assessment.exception;

import java.time.LocalDateTime;

/**
 * Standard error response body returned by the global exception handler.
 *
 * @param timestamp time the error occurred
 * @param status    the HTTP status code
 * @param error     the HTTP status reason phrase
 * @param message   human readable error description
 * @param path      the request URI that triggered the error
 */
public record ApiError(LocalDateTime timestamp, int status, String error, String message, String path) {

    /**
     * Builds an {@link ApiError} for the current moment.
     *
     * @param status  the HTTP status code
     * @param error   the HTTP status reason phrase
     * @param message human readable description
     * @param path    the request URI
     * @return the populated error body
     */
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(LocalDateTime.now(), status, error, message, path);
    }
}