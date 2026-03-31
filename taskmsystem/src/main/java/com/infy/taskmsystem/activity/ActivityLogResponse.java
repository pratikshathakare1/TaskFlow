package com.infy.taskmsystem.activity;

public class ActivityLogResponse {
	private Long id;
	private Long taskId;
	private String actionCode;
	private String message;
	private String createdAt; // ISO string

	public ActivityLogResponse() {
	}

	public ActivityLogResponse(Long id, Long taskId, String actionCode, String message, String createdAt) {
		this.id = id;
		this.taskId = taskId;
		this.actionCode = actionCode;
		this.message = message;
		this.createdAt = createdAt;
	}

	public static ActivityLogResponse from(ActivityLog a) {
		return new ActivityLogResponse(a.getId(), a.getTaskId(), a.getActionCode(), a.getMessage(),
				a.getCreatedAt() != null ? a.getCreatedAt().toString() : null);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getTaskId() {
		return taskId;
	}

	public void setTaskId(Long taskId) {
		this.taskId = taskId;
	}

	public String getActionCode() {
		return actionCode;
	}

	public void setActionCode(String actionCode) {
		this.actionCode = actionCode;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}
}
