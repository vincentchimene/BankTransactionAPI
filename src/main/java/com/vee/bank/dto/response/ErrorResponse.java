package com.vee.bank.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        int status,
        String error,
        List<String> messages,
        LocalDateTime timestamp
) {
    // Factory method for multiple messages (validation errors)
    public static ErrorResponse of(int status, String error, List<String> messages) {
        return new ErrorResponse(status, error, messages, LocalDateTime.now());
    }

    // Factory method for single message
    public static ErrorResponse of(int status, String error, String message) {
        return of(status, error, List.of(message));
    }


}
