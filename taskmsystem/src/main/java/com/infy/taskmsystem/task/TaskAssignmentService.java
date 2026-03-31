package com.infy.taskmsystem.task;

import com.infy.taskmsystem.exception.ForbiddenOperationException;
import com.infy.taskmsystem.exception.ResourceNotFoundException;
import com.infy.taskmsystem.task.dto.AssigneeResponse;
import com.infy.taskmsystem.task.dto.AddAssigneesRequest;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class TaskAssignmentService {

	private final TaskRepository taskRepository;
	private final UserRepository userRepository;

	public TaskAssignmentService(TaskRepository taskRepository, UserRepository userRepository) {
		this.taskRepository = taskRepository;
		this.userRepository = userRepository;
	}

	private User currentUser() {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
	}

	private boolean isOwner(Task task, User me) {
		return task.getUser().getId().equals(me.getId());
	}

	@Transactional(readOnly = true)
	public List<AssigneeResponse> listAssignees(Long taskId) {
		var me = currentUser();
		var task = taskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));

		// Allow owner or assignees to view
		if (!isOwner(task, me) && task.getAssignees().stream().noneMatch(u -> u.getId().equals(me.getId()))) {
			throw new ForbiddenOperationException("You do not have access to this task");
		}

		return task.getAssignees().stream().map(u -> new AssigneeResponse(u.getId(), u.getEmail(), safeFullName(u)))
				.sorted(Comparator.comparing(AssigneeResponse::getEmail)).toList();
	}

	@Transactional
	public List<AssigneeResponse> addAssignees(Long taskId, AddAssigneesRequest req) {
		var me = currentUser();
		var task = taskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));

		if (!isOwner(task, me)) {
			throw new ForbiddenOperationException("Only the owner can assign this task");
		}

		if (req.getUserIds() == null || req.getUserIds().isEmpty())
			return listAssignees(taskId);

		var users = userRepository.findAllById(new HashSet<>(req.getUserIds()));
		if (users.isEmpty())
			return listAssignees(taskId);

		// Prevent assigning the owner redundantly (optional)
		users.removeIf(u -> u.getId().equals(task.getUser().getId()));

		task.getAssignees().addAll(users);
		// no need to save users; JPA will flush the join table
		taskRepository.save(task);

		return listAssignees(taskId);
	}

	@Transactional
	public List<AssigneeResponse> removeAssignee(Long taskId, Long userId) {
		var me = currentUser();
		var task = taskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));

		if (!isOwner(task, me)) {
			throw new ForbiddenOperationException("Only the owner can unassign users");
		}

		task.getAssignees().removeIf(u -> u.getId().equals(userId));
		taskRepository.save(task);

		return listAssignees(taskId);
	}

	private String safeFullName(User u) {
		String n = u.getFullName();
		if (n != null && !n.isBlank())
			return n.trim();
		String e = u.getEmail();
		if (e == null)
			return "User";
		String local = e.contains("@") ? e.substring(0, e.indexOf('@')) : e;
		return local.replace('.', ' ').replace('_', ' ').trim();
	}
}