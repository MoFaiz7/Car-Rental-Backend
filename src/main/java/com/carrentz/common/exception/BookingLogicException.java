package com.carrentz.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// This annotation tells Spring to return a 409 CONFLICT status code
// when this exception is thrown, which is appropriate for a state-related error.
@ResponseStatus(HttpStatus.CONFLICT)
public class BookingLogicException extends RuntimeException {

  public BookingLogicException(String message) {
    super(message);
  }
}