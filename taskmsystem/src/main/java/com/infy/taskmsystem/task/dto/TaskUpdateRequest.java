package com.infy.taskmsystem.task.dto;

import java.time.LocalDate;

import com.infy.taskmsystem.task.TaskPriority;
import com.infy.taskmsystem.task.TaskStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TaskUpdateRequest {

	@NotBlank(message = "Task title is required")
	private String title;

	private String description;

	@NotNull(message = "Due date is required")
	private LocalDate dueDate;

	@NotNull(message = "Status is required")
	private TaskStatus status;
	private TaskPriority priority;

	public TaskUpdateRequest() {
	}

	public TaskUpdateRequest(String title, String description, LocalDate dueDate, TaskStatus status) {
		this.title = title;
		this.description = description;
		this.dueDate = dueDate;
		this.status = status;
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

	public TaskPriority getPriority() {
		return priority;
	}

	public void setPriority(TaskPriority priority) {
		this.priority = priority;
	}

}
