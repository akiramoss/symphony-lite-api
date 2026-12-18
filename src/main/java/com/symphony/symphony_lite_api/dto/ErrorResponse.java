package com.symphony.symphony_lite_api.dto;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(boolean success, String message, Instant timestamp, List<InvalidField> errors) {

    public record InvalidField(String field, String message) {
    }
}
