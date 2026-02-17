package com.example.batch.common.exception;

public class SvfPrintException extends RuntimeException {

    public SvfPrintException(String message, Throwable cause) {
        super(message, cause);
    }

    public SvfPrintException(String message) {
        super(message);
    }
}
