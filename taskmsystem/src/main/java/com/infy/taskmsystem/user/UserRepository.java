package com.infy.taskmsystem.user;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

	// Existing
	boolean existsByEmail(String email);

	Optional<User> findByEmail(String email);

	// NEW → required for Comments + Task ownership checks
	// Spring Security uses Authentication.getName(), which in your app = email
	default Optional<User> findByUsername(String username) {
		return findByEmail(username);
	}

	// Optional: safer login for case-insensitive email
	Optional<User> findByEmailIgnoreCase(String email);

	List<User> findTop10ByEmailContainingIgnoreCase(String q);

	long countByRole(Role role);

	List<User> findByIsActiveTrue();

	List<User> findByIsActiveFalse();

	List<User> findByRole(Role role);

	List<User> findByRoleAndIsActiveTrue(Role role);

	List<User> findByRoleAndIsActiveFalse(Role role);

	@Query("select u from User u where u.isActive = true order by u.fullName asc")
	List<User> findByIsActiveTrueOrderByFullNameAsc();
}