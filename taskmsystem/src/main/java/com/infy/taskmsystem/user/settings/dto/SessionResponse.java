package com.infy.taskmsystem.user.settings.dto;

import java.time.Instant;

public class SessionResponse {

	private String jti;
	private Instant loginAt;
	private Instant lastActive;
	private boolean current;

	/* ---------- Constructors ---------- */

	public SessionResponse() {
	}

	public SessionResponse(String jti, Instant loginAt, Instant lastActive, boolean current) {
		this.jti = jti;
		this.loginAt = loginAt;
		this.lastActive = lastActive;
		this.current = current;
	}

	/* ---------- Getters & Setters ---------- */

	public String getJti() {
		return jti;
	}

	public void setJti(String jti) {
		this.jti = jti;
	}

	public Instant getLoginAt() {
		return loginAt;
	}

	public void setLoginAt(Instant loginAt) {
		this.loginAt = loginAt;
	}

	public Instant getLastActive() {
		return lastActive;
	}

	public void setLastActive(Instant lastActive) {
		this.lastActive = lastActive;
	}

	public boolean isCurrent() {
		return current;
	}

	public void setCurrent(boolean current) {
		this.current = current;
	}
}