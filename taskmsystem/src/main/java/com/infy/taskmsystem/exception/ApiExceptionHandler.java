package com.infy.taskmsystem.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
		String msg = ex.getBindingResult().getFieldErrors().stream().findFirst().map(err -> err.getDefaultMessage())
				.orElse("Validation failed");
		return ResponseEntity.badRequest().body(Map.of("error", msg));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<?> handleIllegalArg(IllegalArgumentException ex) {
		String message = ex.getMessage();
		if ("Invalid email or password".equals(message)) {
			return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password. Please try again."));
		}
		return ResponseEntity.badRequest().body(Map.of("error", message));
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<?> handleNotFound(ResourceNotFoundException ex) {
		return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
	}

	@ExceptionHandler(ForbiddenOperationException.class)
	public ResponseEntity<?> handleForbidden(ForbiddenOperationException ex) {
		return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<?> handleGeneric(Exception ex) {
		// TODO: log ex
		return ResponseEntity.status(500).body(Map.of("error", "Unexpected error"));
	}

	@ExceptionHandler(TimerAlreadyRunningException.class)
	public ResponseEntity<String> handleTimerAlreadyRunning(TimerAlreadyRunningException ex) {

		return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
	}

}
