package com.ipoframe.ipocore.shared.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation
    .MethodArgumentTypeMismatchException;
import org.springframework.web.bind
    .MissingServletRequestParameterException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
        LoggerFactory.getLogger(
            GlobalExceptionHandler.class
        );

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail notFound(
        ResourceNotFoundException ex
    ) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            ex.getMessage()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail badRequest(
        IllegalArgumentException ex
    ) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
        );
    }

    @ExceptionHandler(
        MethodArgumentTypeMismatchException.class
    )
    public ProblemDetail invalidParameter(
        MethodArgumentTypeMismatchException ex
    ) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Invalid parameter: " + ex.getName()
        );
    }

    @ExceptionHandler(
        MissingServletRequestParameterException.class
    )
    public ProblemDetail missingParameter(
        MissingServletRequestParameterException ex
    ) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Missing parameter: " + ex.getParameterName()
        );
    }
}
