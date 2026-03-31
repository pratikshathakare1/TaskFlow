package com.infy.taskmsystem.task.subtask;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.infy.taskmsystem.task.Task;
import com.infy.taskmsystem.task.TaskRepository;
import com.infy.taskmsystem.task.dto.SubtaskResponse;
import com.infy.taskmsystem.task.dto.SubtaskSummaryResponse;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;

@Service
public class SubtaskService {

	private final SubtaskRepository repository;
	private final TaskRepository taskRepository;
	private final UserRepository userRepository;

	public SubtaskService(SubtaskRepository repository, TaskRepository taskRepository, UserRepository userRepository) {
		this.repository = repository;
		this.taskRepository = taskRepository;
		this.userRepository = userRepository;
	}

	/* ================= CREATE SUBTASK ================= */

	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER')")
	public SubtaskResponse create(Long taskId, String title) {

		if (title == null || title.isBlank()) {
			throw new IllegalArgumentException("Subtask title is required");
		}

		Task task = taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task not found"));

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		User currentUser = userRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new RuntimeException("User not found"));

		Subtask subtask = new Subtask();
		subtask.setTask(task);
		subtask.setTitle(title.trim());
		subtask.setCreatedBy(currentUser);
		subtask.setComplete(false);
		subtask.setCreatedAt(LocalDateTime.now());

		Subtask saved = repository.save(subtask);

		return toResponse(saved);
	}

	/* ================= TOGGLE SUBTASK ================= */

	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER')")
	public SubtaskResponse toggle(Long id) {

		Subtask subtask = repository.findById(id).orElseThrow(() -> new RuntimeException("Subtask not found"));

		boolean completed = !subtask.isComplete();
		subtask.setComplete(completed);
		subtask.setCompletedAt(completed ? LocalDateTime.now() : null);

		Subtask saved = repository.save(subtask);

		return toResponse(saved);
	}

	/* ================= FETCH SUBTASKS ================= */

	public List<SubtaskResponse> getByTask(Long taskId) {
		return repository.findByTaskIdOrderByCreatedAtAsc(taskId).stream().map(this::toResponse)
				.collect(Collectors.toList());
	}

	public SubtaskSummaryResponse summary(Long taskId) {
		return new SubtaskSummaryResponse(repository.countByTaskId(taskId),
				repository.countByTaskIdAndIsCompleteTrue(taskId));
	}

	/* ================= DELETE SUBTASK ================= */

	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER')")
	public void delete(Long id) {
		repository.deleteById(id);
	}

	/* ================= ENTITY → DTO MAPPER ================= */

	private SubtaskResponse toResponse(Subtask s) {
		return new SubtaskResponse(s.getId(), s.getTitle(), s.isComplete(), s.getCompletedAt());
	}
}
