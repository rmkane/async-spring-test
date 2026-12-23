package org.acme.common.core.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Error mapping shared by both servers: {@code @RestControllerAdvice} lives in
 * spring-web, so it works for Spring MVC and WebFlux alike.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** Invalid input, e.g. a timeout out of range. */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String badRequest(IllegalArgumentException e) {
        return e.getMessage();
    }
}
