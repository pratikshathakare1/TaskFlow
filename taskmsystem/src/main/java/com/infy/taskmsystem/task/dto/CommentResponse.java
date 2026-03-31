package com.infy.taskmsystem.task.dto;

import java.time.Instant;

public class CommentResponse {
	private Long id;
	private String content;
	private Long authorId;
	private String authorEmail;
	private String authorName; // NEW
	private Instant createdAt;
	private Instant updatedAt;
	private boolean editable;

	public CommentResponse(Long id, String content, Long authorId, String authorEmail, String authorName, // NEW
			Instant createdAt, Instant updatedAt, boolean editable) {
		this.id = id;
		this.content = content;
		this.authorId = authorId;
		this.authorEmail = authorEmail;
		this.authorName = authorName; // NEW
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.editable = editable;
	}

	public Long getId() {
		return id;
	}

	public String getContent() {
		return content;
	}

	public Long getAuthorId() {
		return authorId;
	}

	public String getAuthorEmail() {
		return authorEmail;
	}

	public String getAuthorName() {
		return authorName;
	} // NEW

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public boolean isEditable() {
		return editable;
	}
}