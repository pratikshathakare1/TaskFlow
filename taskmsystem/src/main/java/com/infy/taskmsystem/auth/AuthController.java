package com.infy.taskmsystem.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infy.taskmsystem.dto.AuthResponse;
import com.infy.taskmsystem.dto.LoginRequest;
import com.infy.taskmsystem.dto.RegisterRequest;
import com.infy.taskmsystem.task.timetracking.TimeTrackingService;
import com.infy.taskmsystem.user.UserRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	private final UserRepository userRepository;
	private final TimeTrackingService timeTrackingService;

	public AuthController(AuthService authService, UserRepository userRepository,
			TimeTrackingService timeTrackingService) {
		this.authService = authService;
		this.userRepository = userRepository;
		this.timeTrackingService = timeTrackingService;
	}

	// ✅ Existing endpoints remain unchanged
	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
		authService.register(request);
		return ResponseEntity.status(201).build();
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		AuthResponse res = authService.login(request);
		return ResponseEntity.ok(res);
	}

	// ✅ NEW LOGOUT ENDPOINT
	@PostMapping("/logout")
	public ResponseEntity<Void> logout(Authentication authentication) {

		if (authentication != null) {
			String email = authentication.getName();

			userRepository.findByEmail(email).ifPresent(user -> timeTrackingService.stopAllActiveTimersForUser(user));
		}

		// JWT is stateless → frontend just deletes token
		return ResponseEntity.ok().build();
	}
}
