package org.acme.common.core.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

/**
 * Error mapping shared by both servers: {@code @RestControllerAdvice} lives in
 * spring-web, so it works for Spring MVC and WebFlux alike. Errors use RFC 9457
 * problem details ({@code application/problem+json}).
 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    /** Invalid input, e.g. a timeout out of range. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail badRequest(IllegalArgumentException e) {
        log.debug("Rejected request: {}", e.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        problem.setTitle("Invalid delay request");
        return problem;
    }
}
