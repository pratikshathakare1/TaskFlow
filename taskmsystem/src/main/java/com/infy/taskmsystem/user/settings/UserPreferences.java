package com.infy.taskmsystem.user.settings;

import jakarta.persistence.*;

@Entity
@Table(name = "user_preferences")
public class UserPreferences {

	@Id
	@Column(name = "user_id")
	private Long userId;

	@Enumerated(EnumType.STRING)
	private Theme theme = Theme.LIGHT;

	@Column(name = "notify_assigned")
	private Boolean notifyAssigned = true;

	@Column(name = "notify_comment")
	private Boolean notifyComment = true;

	@Column(name = "notify_subtask")
	private Boolean notifySubtask = true;

	@Column(name = "notify_overdue")
	private Boolean notifyOverdue = true;

	@Column(name = "notify_team")
	private Boolean notifyTeam = true;

	@Column(name = "avatar_colour", length = 7)
	private String avatarColour = "#2563EB";

	@Column(length = 200)
	private String bio;

	/* ---------- Constructors ---------- */

	public UserPreferences() {
	}

	public UserPreferences(Long userId) {
		this.userId = userId;
	}

	/* ---------- Getters & Setters ---------- */

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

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

	public String getAvatarColour() {
		return avatarColour;
	}

	public void setAvatarColour(String avatarColour) {
		this.avatarColour = avatarColour;
	}

	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}
}
