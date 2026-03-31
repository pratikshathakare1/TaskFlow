package com.infy.taskmsystem.task.dto;

import java.time.LocalDateTime;

public class ActiveTimerResponse {

	private final LocalDateTime startTime;
	private final long elapsedSeconds;

	public ActiveTimerResponse(LocalDateTime startTime, long elapsedSeconds) {
		this.startTime = startTime;
		this.elapsedSeconds = elapsedSeconds;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public long getElapsedSeconds() {
		return elapsedSeconds;
	}
}