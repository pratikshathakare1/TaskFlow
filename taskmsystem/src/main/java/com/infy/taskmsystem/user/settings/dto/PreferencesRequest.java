package com.infy.taskmsystem.user.settings.dto;

import com.infy.taskmsystem.user.settings.Theme;

public class PreferencesRequest {

	private Theme theme;

	private Boolean notifyAssigned;
	private Boolean notifyComment;
	private Boolean notifySubtask;
	private Boolean notifyOverdue;
	private Boolean notifyTeam;

	/* ---------- Constructors ---------- */

	public PreferencesRequest() {
	}

	/* ---------- Getters & Setters ---------- */

	public Theme getTheme() {
		return theme;
	}

	public void setTheme(Theme theme) {
		this.theme = theme;
	}

	public Boolean getNotifyAssigned() {
		return notifyAssigned;
	}

	public void setNotifyAssigned(Boolean notifyAssigned) {
		this.notifyAssigned = notifyAssigned;
	}

	public Boolean getNotifyComment() {
		return notifyComment;
	}

	public void setNotifyComment(Boolean notifyComment) {
		this.notifyComment = notifyComment;
	}

	public Boolean getNotifySubtask() {
		return notifySubtask;
	}

	public void setNotifySubtask(Boolean notifySubtask) {
		this.notifySubtask = notifySubtask;
	}

	public Boolean getNotifyOverdue() {
		return notifyOverdue;
	}

	public void setNotifyOverdue(Boolean notifyOverdue) {
		this.notifyOverdue = notifyOverdue;
	}

	public Boolean getNotifyTeam() {
		return notifyTeam;
	}

	public void setNotifyTeam(Boolean notifyTeam) {
		this.notifyTeam = notifyTeam;
	}
}
