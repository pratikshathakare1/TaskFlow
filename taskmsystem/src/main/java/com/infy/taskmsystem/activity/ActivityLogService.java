package com.infy.taskmsystem.activity;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActivityLogService {

	private final ActivityLogRepository repository;

	public ActivityLogService(ActivityLogRepository repository) {
		this.repository = repository;
	}

	@Transactional
	public void log(Long taskId, Long actorId, String actionCode, String message) {
		ActivityLog entry = new ActivityLog(taskId, actorId, actionCode, message);
		repository.save(entry);
	}
}
