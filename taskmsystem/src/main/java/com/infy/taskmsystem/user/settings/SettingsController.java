package com.infy.taskmsystem.user.settings;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.settings.dto.ChangePasswordRequest;
import com.infy.taskmsystem.user.settings.dto.DeleteAccountRequest;
import com.infy.taskmsystem.user.settings.dto.PreferencesRequest;
import com.infy.taskmsystem.user.settings.dto.UpdateProfileRequest;

@RestController
@RequestMapping("/api/users/me")
@PreAuthorize("isAuthenticated()")
public class SettingsController {

	private final SettingsService settingsService;

	public SettingsController(SettingsService settingsService) {
		this.settingsService = settingsService;
	}

	/*
	 * ========================================================= Profile
	 * =========================================================
	 */

	/**
	 * GET /api/users/me Returns current user profile
	 */
	@GetMapping
	public ResponseEntity<User> getProfile() {
		return ResponseEntity.ok(settingsService.getProfile());
	}

	/**
	 * PATCH /api/users/me/profile Update profile details
	 */
	@PatchMapping("/profile")
	public ResponseEntity<User> updateProfile(@RequestBody UpdateProfileRequest request) {

		User updatedUser = settingsService.updateProfile(request);
		return ResponseEntity.ok(updatedUser);
	}

	/*
	 * ========================================================= Password
	 * =========================================================
	 */

	/**
	 * PATCH /api/users/me/password Change account password
	 */
	@PatchMapping("/password")
	public ResponseEntity<Void> changePassword(@RequestBody ChangePasswordRequest request) {

		settingsService.changePassword(request);
		return ResponseEntity.ok().build();
	}

	/*
	 * ========================================================= Preferences (Theme
	 * + Notifications) =========================================================
	 */

	/**
	 * PATCH /api/users/me/preferences Update user preferences
	 */
	@PatchMapping("/preferences")
	public ResponseEntity<UserPreferences> updatePreferences(@RequestBody PreferencesRequest request) {

		UserPreferences prefs = settingsService.updatePreferences(request);
		return ResponseEntity.ok(prefs);
	}

	/*
	 * ========================================================= Account Deletion
	 * =========================================================
	 */

	/**
	 * DELETE /api/users/me Delete own account
	 */
	@DeleteMapping
	public ResponseEntity<Void> deleteAccount(@RequestBody DeleteAccountRequest request) {

		settingsService.deleteAccount(request);
		return ResponseEntity.noContent().build();
	}

	/*
	 * ========================================================= Sessions
	 * =========================================================
	 */

	/**
	 * DELETE /api/users/me/sessions/{jti} Revoke a specific session
	 *
	 * NOTE: expiresAt should match JWT expiry. Frontend sends it or it is parsed
	 * from token.
	 */
	@DeleteMapping("/sessions/{jti}")
	public ResponseEntity<Void> revokeSession(@PathVariable String jti, @RequestParam("expiresAt") Instant expiresAt) {

		settingsService.revokeSession(jti, expiresAt);
		return ResponseEntity.ok().build();
	}
}
