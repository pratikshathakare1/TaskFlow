package com.infy.taskmsystem.exception;

public class TimerAlreadyRunningException extends RuntimeException {
	public TimerAlreadyRunningException(String message) {
		super(message);
	}
}
