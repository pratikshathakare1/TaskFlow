package com.infy.taskmsystem.user.admin;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.infy.taskmsystem.user.Role;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;
import com.infy.taskmsystem.user.admin.dto.BootstrapAdminRequest;

@RestController
@RequestMapping("/api/bootstrap")
public class BootstrapAdminController {

	private final UserRepository users;
	private final PasswordEncoder encoder;

	@Value("${app.rbac.bootstrap.enabled:true}")
	private boolean enabled;

	@Value("${app.rbac.bootstrap.secret:}")
	private String bootstrapSecret;

	public BootstrapAdminController(UserRepository users, PasswordEncoder encoder) {
		this.users = users;
		this.encoder = encoder;
	}

	@PostMapping("/admin")
	@Transactional
	public ResponseEntity<Void> bootstrap(@RequestBody BootstrapAdminRequest req) {
		if (!enabled)
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bootstrap disabled");
		if (users.countByRole(Role.ADMIN) > 0)
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Admin already exists");

		if (req.getSecret() == null || !req.getSecret().equals(bootstrapSecret))
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid bootstrap secret");

		// Promote existing user
		if (req.getExistingUserEmail() != null && !req.getExistingUserEmail().isBlank()) {
			User u = users.findByEmail(req.getExistingUserEmail())
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
			u.setRole(Role.ADMIN);
			u.setActive(true);
			users.save(u);
			return ResponseEntity.status(HttpStatus.CREATED).build();
		}

		// Or create a brand new admin
		if (isBlank(req.getFullName()) || isBlank(req.getEmail()) || isBlank(req.getPassword())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName, email, password required");
		}
		if (users.findByEmail(req.getEmail()).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
		}

		User admin = new User();
		admin.setFullName(req.getFullName());
		admin.setEmail(req.getEmail());
		admin.setPasswordHash(encoder.encode(req.getPassword()));
		admin.setRole(Role.ADMIN);
		admin.setActive(true);
		users.save(admin);

		return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	private static boolean isBlank(String s) {
		return s == null || s.trim().isEmpty();
	}
}
