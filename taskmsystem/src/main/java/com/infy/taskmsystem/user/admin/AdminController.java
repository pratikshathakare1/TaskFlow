package com.infy.taskmsystem.user.admin;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.infy.taskmsystem.team.TeamMemberRepository;
import com.infy.taskmsystem.user.Role;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;
import com.infy.taskmsystem.user.admin.dto.RoleChangeRequest;
import com.infy.taskmsystem.user.admin.dto.StatusChangeRequest;
import com.infy.taskmsystem.user.admin.dto.UserAdminView;
import com.infy.taskmsystem.user.admin.dto.UserEditRequest;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

	private final UserRepository users;
	private final TeamMemberRepository memberships;

	public AdminController(UserRepository users, TeamMemberRepository memberships) {
		this.users = users;
		this.memberships = memberships;
	}

	/*
	 * ===================================================== ✅ NEW: Minimal user
	 * list for Team creation =====================================================
	 */
	@GetMapping("/users/minimal")
	@PreAuthorize("hasRole('ADMIN')")
	public List<Map<String, Object>> listActiveUsersLite() {
		return users.findByIsActiveTrueOrderByFullNameAsc().stream().map(u -> Map.<String, Object>of("id", u.getId(),
				"fullName", u.getFullName(), "email", u.getEmail(), "role", u.getRole().name() // ✅ THIS WAS MISSING AT
																								// RUNTIME
		)).toList();
	}

	/*
	 * ===================================================== Existing endpoints
	 * (UNCHANGED) =====================================================
	 */

	@GetMapping("/users")
	public List<UserAdminView> listUsers(@RequestParam(name = "role", required = false) String role,
			@RequestParam(name = "status", defaultValue = "active") String status) {

		String roleNorm = (role == null || role.isBlank()) ? null : role.trim().toUpperCase();
		String statusNorm = status == null ? "active" : status.trim().toLowerCase();

		List<User> source;
		if (roleNorm == null && "active".equals(statusNorm))
			source = users.findByIsActiveTrue();
		else if (roleNorm == null && "inactive".equals(statusNorm))
			source = users.findByIsActiveFalse();
		else if (roleNorm == null)
			source = users.findAll();
		else {
			Role r = Role.valueOf(roleNorm);
			source = switch (statusNorm) {
			case "active" -> users.findByRoleAndIsActiveTrue(r);
			case "inactive" -> users.findByRoleAndIsActiveFalse(r);
			default -> users.findByRole(r);
			};
		}

		return source.stream().map(u -> new UserAdminView(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(),
				u.isActive(), u.getCreatedAt(), memberships.findTeamNamesByUserId(u.getId()))).toList();
	}

	@PatchMapping("/users/{id}/role")
	@Transactional
	public ResponseEntity<Void> changeRole(@PathVariable Long id, @RequestBody RoleChangeRequest req) {

		User target = users.findById(id).orElseThrow();
		Role newRole = Role.valueOf(req.getRole().toUpperCase());

		if (newRole == Role.ADMIN && target.getRole() != Role.ADMIN && users.countByRole(Role.ADMIN) > 0) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}

		target.setRole(newRole);
		users.save(target);
		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/users/{id}/status")
	@Transactional
	public ResponseEntity<Void> changeStatus(@PathVariable Long id, @RequestBody StatusChangeRequest req) {

		User target = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

		target.setActive(req.isActive());
		users.save(target);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/users/{id}")
	@Transactional
	public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
		User u = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

		if (u.getRole() == Role.ADMIN && users.countByRole(Role.ADMIN) == 1) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete the only Admin user.");
		}

		u.setActive(false);
		u.setDeletedAt(java.time.Instant.now());
		users.save(u);

		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/users/{id}")
	@Transactional
	public ResponseEntity<Void> editUser(@PathVariable Long id, @RequestBody UserEditRequest req) {

		User u = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

		if (req.getFullName() != null && !req.getFullName().isBlank())
			u.setFullName(req.getFullName().trim());

		if (req.getEmail() != null && !req.getEmail().isBlank()) {
			users.findByEmailIgnoreCase(req.getEmail()).filter(x -> !x.getId().equals(id)).ifPresent(x -> {
				throw new ResponseStatusException(HttpStatus.CONFLICT);
			});
			u.setEmail(req.getEmail().trim());
		}

		users.save(u);
		return ResponseEntity.noContent().build();
	}
}
