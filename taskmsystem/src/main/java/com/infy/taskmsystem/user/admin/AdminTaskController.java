package com.infy.taskmsystem.user.admin;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.infy.taskmsystem.task.TaskPriority;
import com.infy.taskmsystem.task.TaskService;
import com.infy.taskmsystem.task.dto.TaskCreateRequest;
import com.infy.taskmsystem.task.dto.TaskResponse;
import com.infy.taskmsystem.user.UserRepository;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminTaskController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public AdminTaskController(TaskService taskService, UserRepository userRepository) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    /**
     * View tasks for a specific user.
     *
     * scope = owner | assigned | all (default = all)
     * priority = LOW | MEDIUM | HIGH (optional)
     */
    @GetMapping("/{userId}/tasks")
    public ResponseEntity<List<TaskResponse>> listUserTasks(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "all") String scope,
            @RequestParam(required = false) TaskPriority priority
    ) {

        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"
            );
        }

        return ResponseEntity.ok(
                taskService.listForUser(userId, scope, priority)
        );
    }

    /**
     * Create a new task FOR a given user (Admin-only).
     * The given user becomes the OWNER of the task.
     */
    @PostMapping("/{userId}/tasks")
    @Transactional
    public ResponseEntity<TaskResponse> createForUser(
            @PathVariable Long userId,
            @RequestBody TaskCreateRequest request
    ) {

        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"
            );
        }

        TaskResponse created =
                taskService.createForUserAsAdmin(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }
}