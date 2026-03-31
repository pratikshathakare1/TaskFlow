package com.infy.taskmsystem.task;

//src/main/java/.../task/TaskAlertsController.java
import com.infy.taskmsystem.task.dto.DueAlertDTO;
import com.infy.taskmsystem.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks/alerts")
public class TaskAlertsController {
	private final TaskRepository repo;
	private final UserRepository users;

	public TaskAlertsController(TaskRepository repo, UserRepository users) {
		this.repo = repo;
		this.users = users;
	}

	@GetMapping
	public List<DueAlertDTO> alerts(Authentication auth, @RequestParam(defaultValue = "3") int soonDays) {
		String email = auth.getName();
		Long userId = users.findByEmail(email).orElseThrow().getId();
		return repo.dueAlertsForUser(userId, Math.max(0, Math.min(soonDays, 14)));
	}
}
