package com.infy.taskmsystem.user;

import java.util.List;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
	private final UserRepository userRepository;

	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		if (!user.isActive()) {
			throw new DisabledException("Account deactivated");
		}

		var authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().name());
		return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPasswordHash(), // keep
																												// your
																												// field
																												// accessor
																												// name
				List.of(authority));
	}

}
