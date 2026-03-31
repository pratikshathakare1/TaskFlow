package com.infy.taskmsystem.user.admin.dto;

public class BootstrapAdminRequest {
	private String existingUserEmail; // optional
	private String fullName; // if creating new
	private String email; // if creating new
	private String password; // if creating new
	private String secret; // must match property

	public String getExistingUserEmail() {
		return existingUserEmail;
	}

	public void setExistingUserEmail(String v) {
		this.existingUserEmail = v;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String v) {
		this.fullName = v;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String v) {
		this.email = v;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String v) {
		this.password = v;
	}

	public String getSecret() {
		return secret;
	}

	public void setSecret(String v) {
		this.secret = v;
	}
}
