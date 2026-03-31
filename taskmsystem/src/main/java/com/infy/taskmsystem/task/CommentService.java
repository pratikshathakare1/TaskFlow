package com.infy.taskmsystem.task;

import com.infy.taskmsystem.exception.ForbiddenOperationException;
import com.infy.taskmsystem.exception.ResourceNotFoundException;
import com.infy.taskmsystem.task.dto.CommentCreateRequest;
import com.infy.taskmsystem.task.dto.CommentResponse;
import com.infy.taskmsystem.task.dto.CommentUpdateRequest;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// ✅ Activity Feed logging (SRS F-EXT-05)
import com.infy.taskmsystem.activity.ActivityLogService;
import com.infy.taskmsystem.activity.ActivityAction;

@Service
public class CommentService {

	private final CommentRepository commentRepository;
	private final TaskRepository taskRepository;
	private final UserRepository userRepository;
	private final ActivityLogService activityLogService; // NEW

	public CommentService(CommentRepository commentRepository, TaskRepository taskRepository,
			UserRepository userRepository, ActivityLogService activityLogService) { // NEW
		this.commentRepository = commentRepository;
		this.taskRepository = taskRepository;
		this.userRepository = userRepository;
		this.activityLogService = activityLogService; // NEW
	}

	private User currentUser() {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
	}

	/**
	 * Prefer full name from User; if empty, derive a readable display from email
	 * local part.
	 */
	private String fullNameOf(User u) {
		String name = u.getFullName();
		if (name != null && !name.isBlank())
			return name.trim();

		String email = u.getEmail();
		if (email == null || email.isBlank())
			return "User";

		String local = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
		String friendly = local.replace('.', ' ').replace('_', ' ').trim();
		return friendly.isEmpty() ? email : friendly;
	}

	@Transactional(readOnly = true)
	public List<CommentResponse> list(Long taskId) {
		var me = currentUser();
		var task = taskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));

		// ✅ Allow owner OR any assignee to view comments
		boolean isOwner = task.getUser().getId().equals(me.getId());
		boolean isAssignee = task.getAssignees().stream().anyMatch(u -> u.getId().equals(me.getId()));
		if (!isOwner && !isAssignee) {
			throw new ForbiddenOperationException("You do not have access to this task");
		}

		return commentRepository.findByTaskIdOrderByCreatedAtAsc(task.getId()).stream()
				.map(c -> new CommentResponse(c.getId(), c.getContent(), c.getAuthor().getId(),
						c.getAuthor().getEmail(), fullNameOf(c.getAuthor()), // show full name
						c.getCreatedAt(), c.getUpdatedAt(), c.getAuthor().getId().equals(me.getId())))
				.toList();
	}

	@Transactional
	public CommentResponse create(Long taskId, CommentCreateRequest req) {
		var me = currentUser();
		var task = taskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));

		// ✅ Allow owner OR any assignee to create comments
		boolean isOwner = task.getUser().getId().equals(me.getId());
		boolean isAssignee = task.getAssignees().stream().anyMatch(u -> u.getId().equals(me.getId()));
		if (!isOwner && !isAssignee) {
			throw new ForbiddenOperationException("You cannot comment on a task you do not have access to");
		}

		// 🔎 Validate content (SRS also implies textarea required)
		String content = (req.getContent() == null) ? "" : req.getContent().trim();
		if (content.isEmpty()) {
			throw new IllegalArgumentException("Comment content cannot be empty");
		}

		var c = new Comment();
		c.setTask(task);
		c.setAuthor(me);
		c.setContent(content);

		var saved = commentRepository.save(c);

		// 📝 Activity Feed — COMMENT_ADDED (SRS F‑EXT‑05)
		// Template: "{actor} commented on "{taskTitle}""
		String actorName = fullNameOf(me);
		String taskTitle = task.getTitle() != null ? task.getTitle() : ("Task #" + task.getId());
		activityLogService.log(saved.getTask().getId(), // taskId
				me.getId(), // actorId
				ActivityAction.COMMENT_ADDED, // action code
				actorName + " commented on \"" + taskTitle + "\"");

		return new CommentResponse(saved.getId(), saved.getContent(), me.getId(), me.getEmail(), actorName, // commenter
																											// name
				saved.getCreatedAt(), saved.getUpdatedAt(), true);
	}

	@Transactional
	public CommentResponse update(Long taskId, Long commentId, CommentUpdateRequest req) {
		var me = currentUser();

		var c = commentRepository.findByIdAndTaskId(commentId, taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

		// Author-only edit (kept as in your implementation; SRS disallows edit, but we
		// won’t break your API)
		if (!c.getAuthor().getId().equals(me.getId())) {
			throw new ForbiddenOperationException("You can only edit your own comments");
		}

		String content = (req.getContent() == null) ? "" : req.getContent().trim();
		if (content.isEmpty()) {
			throw new IllegalArgumentException("Comment content cannot be empty");
		}

		c.setContent(content);
		var saved = commentRepository.save(c);

		// (No activity log for edit — SRS only logs comment creation)
		return new CommentResponse(saved.getId(), saved.getContent(), saved.getAuthor().getId(),
				saved.getAuthor().getEmail(), fullNameOf(saved.getAuthor()), saved.getCreatedAt(), saved.getUpdatedAt(),
				true);
	}

	@Transactional
	public void delete(Long taskId, Long commentId) {
		var me = currentUser();

		var c = commentRepository.findByIdAndTaskId(commentId, taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

		// Author-only delete
		if (!c.getAuthor().getId().equals(me.getId())) {
			throw new ForbiddenOperationException("You can only delete your own comments");
		}

		commentRepository.delete(c);
		// (No activity log for delete — not required by SRS)
	}
}