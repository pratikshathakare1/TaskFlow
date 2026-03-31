// com/infy/tasksystem/activity/ActivityLog.java
package com.infy.taskmsystem.activity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "activity_log")
public class ActivityLog {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "task_id")
	private Long taskId;

	@Column(name = "actor_id", nullable = false)
	private Long actorId;

	@Column(name = "action_code", nullable = false, length = 50)
	private String actionCode;

	@Column(name = "message", nullable = false, length = 500)
	private String message;

	@Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
	private Instant createdAt = Instant.now();

	public ActivityLog() {

	}

	public ActivityLog(Long taskId, Long actorId, String actionCode, String message) {
		this.taskId = taskId;
		this.actorId = actorId;
		this.actionCode = actionCode;
		this.message = message;
		this.createdAt = Instant.now();
	}

	// getters/setters/constructors...
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getTaskId() {
		return taskId;
	}

	public void setTaskId(Long taskId) {
		this.taskId = taskId;
	}

	public Long getActorId() {
		return actorId;
	}

	public void setActorId(Long actorId) {
		this.actorId = actorId;
	}

	public String getActionCode() {
		return actionCode;
	}

	public void setActionCode(String actionCode) {
		this.actionCode = actionCode;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

}