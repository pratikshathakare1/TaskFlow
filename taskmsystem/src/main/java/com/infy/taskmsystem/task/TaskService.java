package com.infy.taskmsystem.task;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.infy.taskmsystem.activity.ActivityAction;
import com.infy.taskmsystem.activity.ActivityLogService;
import com.infy.taskmsystem.common.FileStorageService;
import com.infy.taskmsystem.exception.ForbiddenOperationException;
import com.infy.taskmsystem.exception.ResourceNotFoundException;
import com.infy.taskmsystem.task.dto.TaskAttachmentDto;
import com.infy.taskmsystem.task.dto.TaskCreateRequest;
import com.infy.taskmsystem.task.dto.TaskResponse;
import com.infy.taskmsystem.task.dto.TaskUpdateRequest;
import com.infy.taskmsystem.user.Role;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;

@Service
public class TaskService {

	private static final int MAX_ATTACHMENTS = 5;

	private final TaskRepository taskRepository;
	private final TaskAttachmentRepository attachmentRepository;
	private final UserRepository userRepository;
	private final ActivityLogService activityLogService;
	private final FileStorageService fileStorage;

	@Value("${app.upload-dir}")
	private String uploadDir;

	public TaskService(TaskRepository taskRepository, TaskAttachmentRepository attachmentRepository,
			UserRepository userRepository, ActivityLogService activityLogService, FileStorageService fileStorage) {
		this.taskRepository = taskRepository;
		this.attachmentRepository = attachmentRepository;
		this.userRepository = userRepository;
		this.activityLogService = activityLogService;
		this.fileStorage = fileStorage;
	}

	/*
	 * ===================================================== Helpers
	 * =====================================================
	 */

	private User currentUser() {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		return userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
	}

	private boolean isAdmin(User u) {
		return u != null && u.getRole() == Role.ADMIN;
	}

	/*
	 * ===================================================== Create
	 * =====================================================
	 */

	@Transactional
	public TaskResponse create(TaskCreateRequest req) {
		Task saved = createInternal(req);
		return map(saved);
	}

	@Transactional
	public Task createInternal(TaskCreateRequest req) {
		User actor = currentUser();

		Task task = new Task(req.getTitle(), req.getDescription(), req.getDueDate(), req.getStatus(), actor);

		task.setPriority(req.getPriority() != null ? req.getPriority() : TaskPriority.MEDIUM);

		Task saved = taskRepository.save(task);

		activityLogService.log(saved.getId(), actor.getId(), ActivityAction.TASK_CREATED,
				actor.getFullName() + " created task \"" + saved.getTitle() + "\"");

		return saved;
	}

	/*
	 * ===================================================== Attachments
	 * =====================================================
	 */

	@Transactional
	public void addAttachments(Long taskId, List<MultipartFile> files) throws Exception {
		if (files == null || files.isEmpty())
			return;

		Task task = taskRepository.findById(taskId).orElseThrow(() -> new ResourceNotFoundException("Task not found"));

		int existing = attachmentRepository.findByTask_Id(taskId).size();
		if (existing + files.size() > MAX_ATTACHMENTS) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Maximum 5 attachments allowed per task");
		}

		for (MultipartFile file : files) {
			addAttachment(task, file);
		}
	}

	@Transactional
	private void addAttachment(Task task, MultipartFile file) throws Exception {
		String stored = fileStorage.store(file);

		TaskAttachment a = new TaskAttachment();
		a.setTask(task);
		a.setOriginalFilename(file.getOriginalFilename());
		a.setStoredFilename(stored);
		a.setContentType(file.getContentType());
		a.setFileSize(file.getSize());

		attachmentRepository.save(a);

		activityLogService.log(task.getId(), currentUser().getId(), ActivityAction.TASK_ATTACHMENT_ADDED,
				currentUser().getFullName() + " added attachment \"" + file.getOriginalFilename() + "\"");
	}

	@Transactional
	public void addAttachment(Long taskId, MultipartFile file) throws Exception {
		Task task = taskRepository.findById(taskId).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
		addAttachment(task, file);
	}

	@Transactional
	public void deleteAttachment(Long attachmentId) {
		TaskAttachment a = attachmentRepository.findById(attachmentId)
				.orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));

		User actor = currentUser();
		Task task = a.getTask();

		boolean owner = task.getUser() != null && task.getUser().getId().equals(actor.getId());

		if (!owner && !isAdmin(actor)) {
			throw new ForbiddenOperationException("You cannot delete this attachment");
		}

		attachmentRepository.delete(a);

		activityLogService.log(task.getId(), actor.getId(), ActivityAction.TASK_ATTACHMENT_REMOVED,
				actor.getFullName() + " removed attachment \"" + a.getOriginalFilename() + "\"");
	}

	public TaskAttachmentDownload loadAttachmentAsResource(Long attachmentId) {
		TaskAttachment a = attachmentRepository.findById(attachmentId)
				.orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));

		try {
			Path path = Path.of(uploadDir, a.getStoredFilename());
			Resource resource = new UrlResource(path.toUri());
			return new TaskAttachmentDownload(a.getOriginalFilename(), a.getContentType(), resource);
		} catch (Exception e) {
			throw new ResourceNotFoundException("File not found on disk");
		}
	}

	/*
	 * ===================================================== Read / Update / Delete
	 * =====================================================
	 */

	public TaskResponse get(Long id) {
		User me = currentUser();
		Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));

		boolean isOwner = task.getUser() != null && task.getUser().getId().equals(me.getId());
		boolean isAssignee = task.getAssignees() != null
				&& task.getAssignees().stream().anyMatch(u -> u.getId().equals(me.getId()));

		if (!isOwner && !isAssignee && !isAdmin(me)) {
			throw new ForbiddenOperationException("You do not have access to this task");
		}

		return map(task);
	}

	@Transactional
	public TaskResponse update(Long id, TaskUpdateRequest req) {
		User actor = currentUser();
		Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));

		boolean owner = task.getUser() != null && task.getUser().getId().equals(actor.getId());
		if (!owner && !isAdmin(actor)) {
			throw new ForbiddenOperationException("No permission to update this task");
		}

		if (req.getTitle() != null)
			task.setTitle(req.getTitle());
		if (req.getDescription() != null)
			task.setDescription(req.getDescription());
		if (req.getDueDate() != null)
			task.setDueDate(req.getDueDate());
		if (req.getStatus() != null)
			task.setStatus(req.getStatus());
		if (req.getPriority() != null)
			task.setPriority(req.getPriority());

		Task saved = taskRepository.save(task);

		return map(saved);
	}

	@Transactional
	public void delete(Long id) {
		User actor = currentUser();
		Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));

		boolean owner = task.getUser() != null && task.getUser().getId().equals(actor.getId());
		if (!owner && !isAdmin(actor)) {
			throw new ForbiddenOperationException("No permission to delete task");
		}

		String title = task.getTitle();
		taskRepository.delete(task);

		activityLogService.log(null, actor.getId(), ActivityAction.TASK_DELETED,
				actor.getFullName() + " deleted task \"" + title + "\"");
	}

	/*
	 * ===================================================== Mapping
	 * =====================================================
	 */

	private TaskResponse map(Task t) {
		TaskResponse resp = new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getDueDate(), t.getStatus(),
				t.getCreatedAt(), t.getUpdatedAt(), t.getPriority());

		if (t.getUser() != null) {
			resp.setOwnerId(t.getUser().getId());
			resp.setOwnerName(t.getUser().getFullName());
		}

		if (t.getAssignees() != null) {
			resp.setAssigneeIds(t.getAssignees().stream().map(User::getId).collect(Collectors.toList()));
		}

		resp.setAttachments(
				attachmentRepository.findByTask_Id(t.getId()).stream().map(TaskAttachmentDto::fromEntity).toList());

		return resp;
	}

	public List<TaskResponse> listByScope(String scope, TaskPriority priority) {
		if (scope == null)
			scope = "all";
		scope = scope.toLowerCase();

		List<TaskResponse> base = switch (scope) {
		case "mine" -> listMine();
		case "assigned" -> listAssigned();
		default -> listAllVisibleToMe();
		};

		if (priority == null)
			return base;
		return base.stream().filter(tr -> tr.getPriority() == priority).toList();
	}

	/*
	 * ===================================================== Listing helpers
	 * =====================================================
	 */

	/**
	 * Lists only tasks owned by the current user. Admins receive ALL tasks.
	 */
	public List<TaskResponse> listMine() {
		User me = currentUser();

		if (isAdmin(me)) {
			return taskRepository.findAllByOrderByCreatedAtDesc().stream().map(this::map).toList();
		}

		return taskRepository.findAllByUser_IdOrderByCreatedAtDesc(me.getId()).stream().map(this::map).toList();
	}

	/**
	 * Lists tasks assigned to the current user. Admins receive ALL tasks.
	 */
	public List<TaskResponse> listAssigned() {
		User me = currentUser();

		if (isAdmin(me)) {
			return taskRepository.findAllByOrderByCreatedAtDesc().stream().map(this::map).toList();
		}

		return taskRepository.findAssignedToUserOrderByCreatedAtDesc(me.getId()).stream().map(this::map).toList();
	}

	/**
	 * Lists tasks owned by OR assigned to the current user. Admins receive ALL
	 * tasks.
	 */
	public List<TaskResponse> listAllVisibleToMe() {
		User me = currentUser();

		if (isAdmin(me)) {
			return taskRepository.findAllByOrderByCreatedAtDesc().stream().map(this::map).toList();
		}

		return taskRepository.findOwnedOrAssignedOrderByCreatedAtDesc(me.getId()).stream().map(this::map).toList();
	}

	 @Transactional(readOnly = true)
	public List<TaskResponse> listForUser(Long userId, String scope, TaskPriority priority) {
		User actor = currentUser();

		if (!isAdmin(actor)) {
			throw new ForbiddenOperationException("Only Admin can list tasks for another user");
		}

		if (scope == null)
			scope = "all";
		scope = scope.toLowerCase();

		List<Task> tasks = switch (scope) {
		case "owner" -> taskRepository.findAllByUser_IdOrderByCreatedAtDesc(userId);

		case "assigned" -> taskRepository.findAssignedToUserOrderByCreatedAtDesc(userId);

		default -> taskRepository.findOwnedOrAssignedOrderByCreatedAtDesc(userId);
		};

		return tasks.stream().filter(t -> priority == null || t.getPriority() == priority).map(this::map).toList();
	}
	
	@Transactional
	public TaskResponse createForUserAsAdmin(
	        Long ownerUserId,
	        TaskCreateRequest request
	) {
	    User actor = currentUser();

	    if (!isAdmin(actor)) {
	        throw new ForbiddenOperationException(
	                "Only Admin can create tasks for another user"
	        );
	    }

	    User owner = userRepository.findById(ownerUserId)
	            .orElseThrow(() ->
	                new ResourceNotFoundException("Owner user not found")
	            );

	    Task task = new Task(
	            request.getTitle(),
	            request.getDescription(),
	            request.getDueDate(),
	            request.getStatus(),
	            owner
	    );

	    task.setPriority(
	            request.getPriority() != null
	                    ? request.getPriority()
	                    : TaskPriority.MEDIUM
	    );

	    Task saved = taskRepository.save(task);

	    activityLogService.log(
	            saved.getId(),
	            actor.getId(),
	            ActivityAction.TASK_CREATED,
	            actor.getFullName()
	                + " created task \""
	                + saved.getTitle()
	                + "\" for "
	                + owner.getFullName()
	    );

	    return map(saved);
	}

}
