package com.infy.taskmsystem.exception;

public class ForbiddenOperationException extends RuntimeException {
  public ForbiddenOperationException(String message) { super(message); }
}