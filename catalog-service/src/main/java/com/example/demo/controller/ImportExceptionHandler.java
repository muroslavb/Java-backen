package com.example.demo.controller;

import com.example.demo.importer.DuplicateImportFileException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ImportExceptionHandler {
    @ExceptionHandler(DuplicateImportFileException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String duplicate(DuplicateImportFileException exception) { return exception.getMessage(); }
}
