package com.infy.taskmsystem.user.settings.dto;

public class UpdateProfileRequest {

	private String fullName;
	private String email;
	private String currentPassword;
	private String avatarColour;
	private String bio;

	/* ---------- Constructors ---------- */

	public UpdateProfileRequest() {
	}

	/* ---------- Getters & Setters ---------- */

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCurrentPassword() {
		return currentPassword;
	}

	public void setCurrentPassword(String currentPassword) {
		this.currentPassword = currentPassword;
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
