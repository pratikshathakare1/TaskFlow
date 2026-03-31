package com.infy.taskmsystem.user.admin.dto;

import java.time.Instant;
import java.util.List;

public class UserAdminView {
	private Long id;
	private String fullName;
	private String email;
	private String role;
	private boolean active;
	private Instant createdAt;

	// NEW
	private List<String> teams;

	public UserAdminView() {
	}

	public UserAdminView(Long id, String fullName, String email, String role, boolean active, Instant createdAt,
			List<String> teams) {
		this.id = id;
		this.fullName = fullName;
		this.email = email;
		this.role = role;
		this.active = active;
		this.createdAt = createdAt;
		this.teams = teams;
	}

	public Long getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public String getEmail() {
		return email;
	}

	public String getRole() {
		return role;
	}

	public boolean isActive() {
		return active;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public List<String> getTeams() {
		return teams;
	}

	public void setTeams(List<String> teams) {
		this.teams = teams;
	}
}