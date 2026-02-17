package com.example.batch.common.exception;

public class BatchBusinessException extends RuntimeException {

    public BatchBusinessException(String message) {
        super(message);
    }

    public BatchBusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
