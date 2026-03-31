package com.infy.taskmsystem.user;

import com.infy.taskmsystem.user.dto.UserLookupResponse;
import com.infy.taskmsystem.exception.ResourceNotFoundException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserSearchController {

    private final UserRepository userRepository;

    public UserSearchController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Existing: typeahead search
    @GetMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<UserLookupResponse> search(@RequestParam("q") String q) {
        if (q == null || q.trim().isEmpty()) return List.of();
        return userRepository.findTop10ByEmailContainingIgnoreCase(q.trim())
                .stream()
                .map(u -> new UserLookupResponse(u.getId(), u.getEmail(), safeFullName(u)))
                .toList();
    }

    // ✅ NEW: exact lookup by email (case-insensitive)
    @GetMapping(value = "/by-email", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserLookupResponse byEmail(@RequestParam("email") String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ResourceNotFoundException("Email required");
        }
        var user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        return new UserLookupResponse(user.getId(), user.getEmail(), safeFullName(user));
    }

    private String safeFullName(User u) {
        String n = u.getFullName();
        if (n != null && !n.isBlank()) return n.trim();
        String e = u.getEmail();
        if (e == null) return "User";
        String local = e.contains("@") ? e.substring(0, e.indexOf('@')) : e;
        return local.replace('.', ' ').replace('_', ' ').trim();
    }
}