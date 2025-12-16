package edu.epam.rd.autotasks.gymcrm.dto.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        LocalDateTime timestamp,
        String error,
        String message,

        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        Map<String, String> fieldErrors
) {

    public static ErrorResponse of(String error, String message) {
        return new ErrorResponse(LocalDateTime.now(), error, message, null);
    }

    public static ErrorResponse of(String error, String message, Map<String, String> fieldErrors) {
        return new ErrorResponse(LocalDateTime.now(), error, message, fieldErrors);
    }
}