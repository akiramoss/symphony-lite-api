package com.symphony.symphony_lite_api.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** A request field breaks a rule that Bean Validation cannot express. */
@Getter
public class InvalidFieldException extends ApiException {

    private final String field;

    public InvalidFieldException(String field, String message) {
        super(HttpStatus.BAD_REQUEST, message);
        this.field = field;
    }
}
