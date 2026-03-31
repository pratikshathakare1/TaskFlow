package com.infy.taskmsystem.task.dto;

import java.time.LocalDate;

public class TaskTimeLogResponse {

	private Long id;
	private Integer durationMinutes;
	private LocalDate logDate;
	private boolean manual;
	private String note;
	private String loggedByName;

	public TaskTimeLogResponse(Long id, Integer durationMinutes, LocalDate logDate, boolean manual, String note,
			String loggedByName) {
		this.id = id;
		this.durationMinutes = durationMinutes;
		this.logDate = logDate;
		this.manual = manual;
		this.note = note;
		this.loggedByName = loggedByName;
	}

	public Long getId() {
		return id;
	}

	public Integer getDurationMinutes() {
		return durationMinutes;
	}

	public LocalDate getLogDate() {
		return logDate;
	}

	public boolean isManual() {
		return manual;
	}

	public String getNote() {
		return note;
	}

	public String getLoggedByName() {
		return loggedByName;
	}
}