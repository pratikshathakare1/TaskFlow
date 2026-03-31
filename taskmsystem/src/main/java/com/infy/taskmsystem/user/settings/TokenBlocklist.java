package com.infy.taskmsystem.user.settings;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "token_blocklist")
public class TokenBlocklist {

	@Id
	@Column(length = 100)
	private String jti;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "revoked_at", nullable = false)
	private Instant revokedAt;

	@Column(name = "expires_at", nullable = false)
	private Instant expiresAt;

	/* ---------- Constructors ---------- */

	public TokenBlocklist() {
	}

	public TokenBlocklist(String jti, Long userId, Instant expiresAt) {
		this.jti = jti;
		this.userId = userId;
		this.revokedAt = Instant.now();
		this.expiresAt = expiresAt;
	}

	/* ---------- Getters & Setters ---------- */

	public String getJti() {
		return jti;
	}

	public void setJti(String jti) {
		this.jti = jti;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Instant getRevokedAt() {
		return revokedAt;
	}

	public void setRevokedAt(Instant revokedAt) {
		this.revokedAt = revokedAt;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(Instant expiresAt) {
		this.expiresAt = expiresAt;
	}
}
