package com.queryprocessing.exception;

// Exception: Thrown when a query processing algorithm encounters an error.

public class QueryProcessingException extends RuntimeException {
    public QueryProcessingException(String message) {
        super(message);
    }

    public QueryProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
