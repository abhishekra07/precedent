package com.codelabs.precedent.ingestion;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class IngestionInProgressException extends RuntimeException {

    IngestionInProgressException() {
        super("Ingestion is already running");
    }
}
