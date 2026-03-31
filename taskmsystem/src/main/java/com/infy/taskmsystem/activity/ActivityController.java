package com.infy.taskmsystem.activity;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infy.taskmsystem.user.UserRepository;

//com.infy.taskmsystem.activity.ActivityController
@RestController
@RequestMapping("/api/activity")
public class ActivityController {

	private final ActivityLogRepository repository;
	private final UserRepository userRepository;

	public ActivityController(ActivityLogRepository repository, UserRepository userRepository) {
		this.repository = repository;
		this.userRepository = userRepository;
	}

	@GetMapping
	public ResponseEntity<List<ActivityLogResponse>> getRecent(Authentication auth) {
		String email = auth.getName(); // JWT subject is email in your app
		var user = userRepository.findByEmail(email)
				.orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
		Long userId = user.getId();

		var page = PageRequest.of(0, 20);
		var items = repository.findRecentForUser(userId, page).stream().map(ActivityLogResponse::from).toList();
		return ResponseEntity.ok(items);
	}
}