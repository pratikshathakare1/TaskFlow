package com.infy.taskmsystem.user.settings;

import java.time.Instant;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infy.taskmsystem.exception.ForbiddenOperationException;
import com.infy.taskmsystem.exception.ResourceNotFoundException;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;
import com.infy.taskmsystem.user.settings.dto.ChangePasswordRequest;
import com.infy.taskmsystem.user.settings.dto.DeleteAccountRequest;
import com.infy.taskmsystem.user.settings.dto.PreferencesRequest;
import com.infy.taskmsystem.user.settings.dto.UpdateProfileRequest;

@Service
@Transactional
public class SettingsService {

	private final UserRepository userRepository;
	private final UserPreferencesRepository preferencesRepository;
	private final TokenBlocklistRepository tokenBlocklistRepository;
	private final PasswordEncoder passwordEncoder;

	public SettingsService(UserRepository userRepository, UserPreferencesRepository preferencesRepository,
			TokenBlocklistRepository tokenBlocklistRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.preferencesRepository = preferencesRepository;
		this.tokenBlocklistRepository = tokenBlocklistRepository;
		this.passwordEncoder = passwordEncoder;
	}

	/*
	 * ========================================================= Helper methods
	 * =========================================================
	 */

	private User getCurrentUser() {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();

		return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	private UserPreferences getOrCreatePreferences(Long userId) {
		return preferencesRepository.findById(userId)
				.orElseGet(() -> preferencesRepository.save(new UserPreferences(userId)));
	}

	/*
	 * ========================================================= Profile
	 * =========================================================
	 */

	public User getProfile() {
		return getCurrentUser();
	}

	public User updateProfile(UpdateProfileRequest request) {
		User user = getCurrentUser();

		/* ----- Update full name ----- */
		if (request.getFullName() != null) {
			user.setFullName(request.getFullName());
		}

		/* ----- Update email (requires password validation) ----- */
		if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(user.getEmail())) {

			if (request.getCurrentPassword() == null
					|| !passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
				throw new ForbiddenOperationException("Current password is incorrect");
			}

			user.setEmail(request.getEmail());
		}

		/* ----- Update preferences (avatar & bio live here) ----- */
		UserPreferences prefs = getOrCreatePreferences(user.getId());

		if (request.getAvatarColour() != null) {
			prefs.setAvatarColour(request.getAvatarColour());
		}

		if (request.getBio() != null) {
			prefs.setBio(request.getBio());
		}

		preferencesRepository.save(prefs);
		return userRepository.save(user);
	}

	/*
	 * ========================================================= Password
	 * =========================================================
	 */

	public void changePassword(ChangePasswordRequest request) {
		User user = getCurrentUser();

		if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
			throw new ForbiddenOperationException("Current password is incorrect");
		}

		if (request.getNewPassword() == null || request.getNewPassword().length() < 8) {
			throw new ForbiddenOperationException("New password must be at least 8 characters");
		}

		user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
		userRepository.save(user);

		// Optional hardening:
		// revokeAllOtherSessions(user, currentJti)
	}

	/*
	 * ========================================================= Preferences (Theme
	 * + Notifications) =========================================================
	 */

	public UserPreferences updatePreferences(PreferencesRequest request) {
		User user = getCurrentUser();
		UserPreferences prefs = getOrCreatePreferences(user.getId());

		if (request.getTheme() != null) {
			prefs.setTheme(request.getTheme());
		}
		if (request.getNotifyAssigned() != null) {
			prefs.setNotifyAssigned(request.getNotifyAssigned());
		}
		if (request.getNotifyComment() != null) {
			prefs.setNotifyComment(request.getNotifyComment());
		}
		if (request.getNotifySubtask() != null) {
			prefs.setNotifySubtask(request.getNotifySubtask());
		}
		if (request.getNotifyOverdue() != null) {
			prefs.setNotifyOverdue(request.getNotifyOverdue());
		}
		if (request.getNotifyTeam() != null) {
			prefs.setNotifyTeam(request.getNotifyTeam());
		}

		return preferencesRepository.save(prefs);
	}

	/*
	 * ========================================================= Account Deletion
	 * =========================================================
	 */

	public void deleteAccount(DeleteAccountRequest request) {
		User user = getCurrentUser();

		if (!user.getEmail().equalsIgnoreCase(request.getConfirmEmail())) {
			throw new ForbiddenOperationException("Email confirmation does not match");
		}

		// HARD DELETE as chosen
//		preferencesRepository.deleteById(user.getId());
//		userRepository.delete(user);

		// ✅ SOFT DELETE
		user.setActive(false);
		user.setDeletedAt(Instant.now());
		userRepository.save(user);
	}

	/*
	 * ========================================================= Sessions & Token
	 * blocklist =========================================================
	 */

	public void revokeSession(String jti, Instant expiresAt) {
		User user = getCurrentUser();

		TokenBlocklist block = new TokenBlocklist(jti, user.getId(), expiresAt);

		tokenBlocklistRepository.save(block);
	}
}
