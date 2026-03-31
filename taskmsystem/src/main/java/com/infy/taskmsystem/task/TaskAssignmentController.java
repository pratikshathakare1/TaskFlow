package com.infy.taskmsystem.task;

import com.infy.taskmsystem.task.dto.AddAssigneesRequest;
import com.infy.taskmsystem.task.dto.AssigneeResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/assignees")
public class TaskAssignmentController {

	private final TaskAssignmentService service;

	public TaskAssignmentController(TaskAssignmentService service) {
		this.service = service;
	}

	@GetMapping
	public List<AssigneeResponse> list(@PathVariable Long taskId) {
		return service.listAssignees(taskId);
	}

	@PostMapping
	public ResponseEntity<List<AssigneeResponse>> add(@PathVariable Long taskId,
			@Valid @RequestBody AddAssigneesRequest req) {
		var updated = service.addAssignees(taskId, req);
		return ResponseEntity.ok(updated);
	}

	@DeleteMapping("/{userId}")
	public ResponseEntity<List<AssigneeResponse>> remove(@PathVariable Long taskId, @PathVariable Long userId) {
		var updated = service.removeAssignee(taskId, userId);
		return ResponseEntity.ok(updated);
	}
}