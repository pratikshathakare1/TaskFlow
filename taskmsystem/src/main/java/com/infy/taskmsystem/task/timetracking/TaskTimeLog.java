package com.infy.taskmsystem.task.timetracking;

import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;

import com.infy.taskmsystem.task.Task;
import com.infy.taskmsystem.user.User;

@Entity
@Table(name = "task_time_logs")
public class TaskTimeLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "task_id")
	private Task task;

	@ManyToOne(optional = false)
	@JoinColumn(name = "logged_by")
	private User loggedBy;

	@Column(nullable = false)
	private Integer durationMinutes;

	@Column(nullable = false)
	private LocalDate logDate;

	private String note;

	@Column(name = "is_manual", nullable = false)
	private boolean manual;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	public TaskTimeLog() {
	}

	public Long getId() {
		return id;
	}

	public Task getTask() {
		return task;
	}

	public void setTask(Task task) {
		this.task = task;
	}

	public User getLoggedBy() {
		return loggedBy;
	}

	public void setLoggedBy(User loggedBy) {
		this.loggedBy = loggedBy;
	}

	public Integer getDurationMinutes() {
		return durationMinutes;
	}

	public void setDurationMinutes(Integer durationMinutes) {
		this.durationMinutes = durationMinutes;
	}

	public LocalDate getLogDate() {
		return logDate;
	}

	public void setLogDate(LocalDate logDate) {
		this.logDate = logDate;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public boolean isManual() {
		return manual;
	}

	public void setManual(boolean manual) {
		this.manual = manual;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}