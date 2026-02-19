package com.carrentz.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception for failures related to the email sending service.
 * * This is a RuntimeException so it will trigger a transactional rollback
 * if thrown during a @Transactional method.
 */
@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // 500
public class EmailSendingException extends RuntimeException {

    public EmailSendingException(String message) {
        super(message);
    }

    public EmailSendingException(String message, Throwable cause) {
        super(message, cause);
    }
}
