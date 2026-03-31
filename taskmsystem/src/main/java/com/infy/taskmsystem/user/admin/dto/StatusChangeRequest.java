package com.infy.taskmsystem.user.admin.dto;

public class StatusChangeRequest {
	private boolean active;

	public StatusChangeRequest() {
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
