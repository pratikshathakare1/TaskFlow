package com.infy.taskmsystem.task.timetracking;

import java.time.LocalDateTime;
import jakarta.persistence.*;

import com.infy.taskmsystem.task.Task;
import com.infy.taskmsystem.user.User;

@Entity
@Table(name = "active_timers", uniqueConstraints = @UniqueConstraint(columnNames = { "task_id", "user_id" }))
public class ActiveTimer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "task_id")
	private Task task;

	@ManyToOne(optional = false)
	@JoinColumn(name = "user_id")
	private User user;

	@Column(nullable = false)
	private LocalDateTime startTime;

	public ActiveTimer() {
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

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}
}