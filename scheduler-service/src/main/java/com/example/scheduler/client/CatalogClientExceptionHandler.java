package com.example.scheduler.client;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CatalogClientExceptionHandler {
    @ExceptionHandler(CatalogNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(CatalogNotFoundException exception) { return exception.getMessage(); }

    @ExceptionHandler(CatalogUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String unavailable(CatalogUnavailableException exception) { return exception.getMessage(); }

    @ExceptionHandler(CatalogCircuitOpenException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String circuitOpen(CatalogCircuitOpenException exception) { return exception.getMessage(); }
}
