package com.infy.taskmsystem.task.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.infy.taskmsystem.task.TaskPriority;
import com.infy.taskmsystem.task.TaskStatus;

public class TaskResponse {

	private Long id;
	private String title;
	private String description;
	private LocalDate dueDate;
	private TaskStatus status;
	private Instant createdAt;
	private Instant updatedAt;
	private TaskPriority priority;

	private Long ownerId;
	private String ownerName;
	private List<Long> assigneeIds;

	// ✅ NEW
	private List<TaskAttachmentDto> attachments;

	public TaskResponse() {
	}

	public TaskResponse(Long id, String title, String description, LocalDate dueDate, TaskStatus status,
			Instant createdAt, Instant updatedAt, TaskPriority priority) {
		this.id = id;
		this.title = title;
		this.description = description;
		this.dueDate = dueDate;
		this.status = status;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.priority = priority;
	}

	// getters and setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public TaskStatus getStatus() {
		return status;
	}

	public void setStatus(TaskStatus status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}

	public TaskPriority getPriority() {
		return priority;
	}

	public void setPriority(TaskPriority priority) {
		this.priority = priority;
	}

	public Long getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Long ownerId) {
		this.ownerId = ownerId;
	}

	public String getOwnerName() {
		return ownerName;
	}

	public void setOwnerName(String ownerName) {
		this.ownerName = ownerName;
	}

	public List<Long> getAssigneeIds() {
		return assigneeIds;
	}

	public void setAssigneeIds(List<Long> assigneeIds) {
		this.assigneeIds = assigneeIds;
	}

	public List<TaskAttachmentDto> getAttachments() {
		return attachments;
	}

	public void setAttachments(List<TaskAttachmentDto> attachments) {
		this.attachments = attachments;
	}
}
