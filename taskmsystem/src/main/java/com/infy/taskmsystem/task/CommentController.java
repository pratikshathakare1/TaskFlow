package com.infy.taskmsystem.task;

import com.infy.taskmsystem.task.dto.CommentCreateRequest;
import com.infy.taskmsystem.task.dto.CommentResponse;
import com.infy.taskmsystem.task.dto.CommentUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
public class CommentController {

	private final CommentService service;

	public CommentController(CommentService service) {
		this.service = service;
	}

	@GetMapping
	public List<CommentResponse> list(@PathVariable Long taskId) {
		return service.list(taskId);
	}

	@PostMapping
	public ResponseEntity<CommentResponse> create(@PathVariable Long taskId,
			@Valid @RequestBody CommentCreateRequest req) {
		var created = service.create(taskId, req);
		return ResponseEntity.created(URI.create("/api/tasks/" + taskId + "/comments/" + created.getId()))
				.body(created);
	}

	@PutMapping("/{commentId}")
	public CommentResponse update(@PathVariable Long taskId, @PathVariable Long commentId,
			@Valid @RequestBody CommentUpdateRequest req) {
		return service.update(taskId, commentId, req);
	}

	@DeleteMapping("/{commentId}")
	public ResponseEntity<Void> delete(@PathVariable Long taskId, @PathVariable Long commentId) {
		service.delete(taskId, commentId);
		return ResponseEntity.noContent().build();
	}
}