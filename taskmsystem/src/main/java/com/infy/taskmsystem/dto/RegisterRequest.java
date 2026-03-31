package com.infy.taskmsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

	@NotBlank(message = "Full name is required")
	private String fullName;

	@NotBlank
	@Email(message = "Please enter a valid email address")
	private String email;

	@NotBlank
	@Size(min = 8, message = "Password must be at least 8 characters")
	private String password;

	@NotBlank
	private String confirmPassword;

	public RegisterRequest() {
	}

	public RegisterRequest(String fullName, String email, String password, String confirmPassword) {
		this.fullName = fullName;
		this.email = email;
		this.password = password;
		this.confirmPassword = confirmPassword;
	}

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

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getConfirmPassword() {
		return confirmPassword;
	}

	public void setConfirmPassword(String confirmPassword) {
		this.confirmPassword = confirmPassword;
	}
}
