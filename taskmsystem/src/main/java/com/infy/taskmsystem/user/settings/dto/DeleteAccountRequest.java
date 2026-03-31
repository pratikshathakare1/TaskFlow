package com.infy.taskmsystem.user.settings.dto;

public class DeleteAccountRequest {

	private String confirmEmail;

	/* ---------- Constructors ---------- */

	public DeleteAccountRequest() {
	}

	/* ---------- Getters & Setters ---------- */

	public String getConfirmEmail() {
		return confirmEmail;
	}

	public void setConfirmEmail(String confirmEmail) {
		this.confirmEmail = confirmEmail;
	}
}
