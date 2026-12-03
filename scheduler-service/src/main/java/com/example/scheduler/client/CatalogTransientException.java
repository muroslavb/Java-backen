package com.example.scheduler.client;

public class CatalogTransientException extends CatalogUnavailableException {
    public CatalogTransientException(String message, Throwable cause) { super(message, cause); }
}
