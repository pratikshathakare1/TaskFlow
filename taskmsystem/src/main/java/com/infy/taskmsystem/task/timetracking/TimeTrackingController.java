package com.infy.taskmsystem.task.timetracking;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.infy.taskmsystem.task.dto.ActiveTimerResponse;
import com.infy.taskmsystem.task.dto.TaskTimeLogResponse;
import com.infy.taskmsystem.task.dto.TaskTimeManualRequest;

@RestController
@RequestMapping("/api")
public class TimeTrackingController {

	private final TimeTrackingService service;

	public TimeTrackingController(TimeTrackingService service) {
		this.service = service;
	}

	/* ================= TIMER ================= */

	@PostMapping("/tasks/{taskId}/timer/start")
	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER')")
	public ResponseEntity<Void> start(@PathVariable Long taskId) {
		service.startTimer(taskId);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/tasks/{taskId}/timer/stop")
	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER')")
	public ResponseEntity<Void> stop(@PathVariable Long taskId) {
		service.stopTimer(taskId);
		return ResponseEntity.ok().build();
	}

	/* ================= MANUAL LOG ================= */

	@PostMapping("/tasks/{taskId}/time-logs")
	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER')")
	public ResponseEntity<Void> manual(@PathVariable Long taskId, @Valid @RequestBody TaskTimeManualRequest req) {
		service.manualLog(taskId, req.getDurationMinutes(), req.getLogDate(), req.getNote());
		return ResponseEntity.ok().build();
	}

	/* ================= LOGS ================= */

	@GetMapping("/tasks/{taskId}/time-logs")
	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER','VIEWER')")
	public ResponseEntity<List<TaskTimeLogResponse>> logs(@PathVariable Long taskId) {
		return ResponseEntity.ok(service.logs(taskId));
	}

	@GetMapping("/tasks/{taskId}/time-logs/total")
	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER','VIEWER')")
	public ResponseEntity<Map<String, Integer>> total(@PathVariable Long taskId) {
		return ResponseEntity.ok(Map.of("totalMinutes", service.totalMinutes(taskId)));
	}

	/* ================= ACTIVE TIMER ================= */

	@GetMapping("/tasks/{taskId}/timer/active")
	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER')")
	public ResponseEntity<ActiveTimerResponse> active(@PathVariable Long taskId) {
		return service.getActiveTimer(taskId).map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
	}
}