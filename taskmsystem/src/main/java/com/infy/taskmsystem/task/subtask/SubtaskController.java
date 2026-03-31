package com.infy.taskmsystem.task.subtask;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infy.taskmsystem.task.dto.SubtaskCreateRequest;
import com.infy.taskmsystem.task.dto.SubtaskResponse;
import com.infy.taskmsystem.task.dto.SubtaskSummaryResponse;

@RestController
@RequestMapping("/api")
public class SubtaskController {

	private final SubtaskService service;

	public SubtaskController(SubtaskService service) {
		this.service = service;
	}

	@GetMapping("/tasks/{taskId}/subtasks")
	public List<SubtaskResponse> getByTask(@PathVariable Long taskId) {
		return service.getByTask(taskId);
	}

	@PostMapping("/tasks/{taskId}/subtasks")
	public SubtaskResponse create(@PathVariable Long taskId, @RequestBody SubtaskCreateRequest request) {
		return service.create(taskId, request.getTitle());
	}

	@PatchMapping("/subtasks/{id}/toggle")
	public SubtaskResponse toggle(@PathVariable Long id) {
		return service.toggle(id);
	}

	@DeleteMapping("/subtasks/{id}")
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}

	@GetMapping("/tasks/{taskId}/subtasks/summary")
	public SubtaskSummaryResponse summary(@PathVariable Long taskId) {
		return service.summary(taskId);
	}
}