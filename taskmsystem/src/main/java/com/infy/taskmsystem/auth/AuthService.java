package com.infy.taskmsystem.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.infy.taskmsystem.dto.AuthResponse;
import com.infy.taskmsystem.dto.LoginRequest;
import com.infy.taskmsystem.dto.RegisterRequest;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	public void register(RegisterRequest req) {
		if (!StringUtils.hasText(req.getPassword()) || !req.getPassword().equals(req.getConfirmPassword())) {
			throw new IllegalArgumentException("Passwords do not match");
		}
		if (userRepository.existsByEmail(req.getEmail())) {
			throw new IllegalArgumentException("Email already registered");
		}
		String hashed = passwordEncoder.encode(req.getPassword());
		User u = new User(req.getFullName(), req.getEmail(), hashed);
		userRepository.save(u);
	}

	public AuthResponse login(LoginRequest req) {
		User u = userRepository.findByEmail(req.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

		if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
		}

		String token = jwtService.generateTokenForUser(u);
		return new AuthResponse(token, u.getId(), u.getFullName(), u.getEmail(), u.getRole().name());
	}

}
