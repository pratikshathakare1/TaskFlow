package com.infy.taskmsystem.task;

import com.infy.taskmsystem.task.dto.TaskSummaryDTO;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks/summary")
public class TaskSummaryController {

	private final TaskRepository repository;
	private final UserRepository userRepository;

	public TaskSummaryController(TaskRepository repository, UserRepository userRepository) {
		this.repository = repository;
		this.userRepository = userRepository;
	}

	@GetMapping
	public ResponseEntity<TaskSummaryDTO> summary(Authentication auth) {
		String email = auth.getName(); // your principal is EMAIL
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
		return ResponseEntity.ok(repository.summaryForUser(user.getId()));
	}
}