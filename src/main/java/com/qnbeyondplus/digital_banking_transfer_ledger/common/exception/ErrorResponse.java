package com.qnbeyondplus.digital_banking_transfer_ledger.common.exception;

import java.time.LocalDateTime;
import java.util.Map;

public class ErrorResponse {

    private final String code;
    private final String message;
    private final LocalDateTime timestamp;
    private final Map<String, String> errors;

    // Constructor for normal errors
    public ErrorResponse(
            String code,
            String message,
            LocalDateTime timestamp
    ) {
        this.code = code;
        this.message = message;
        this.timestamp = timestamp;
        this.errors = null;
    }

    // Constructor for validation errors
    public ErrorResponse(
            String code,
            String message,
            LocalDateTime timestamp,
            Map<String, String> errors
    ) {
        this.code = code;
        this.message = message;
        this.timestamp = timestamp;
        this.errors = errors;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}