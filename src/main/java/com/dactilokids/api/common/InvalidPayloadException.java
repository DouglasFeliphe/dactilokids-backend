package com.dactilokids.api.common;

public class InvalidPayloadException extends RuntimeException {

  public InvalidPayloadException(String message, Throwable cause) {
    super(message, cause);
  }

  public InvalidPayloadException(String message) {
    super(message);
  }
}
