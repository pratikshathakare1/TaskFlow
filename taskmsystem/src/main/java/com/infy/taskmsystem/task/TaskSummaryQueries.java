package com.infy.taskmsystem.task;

import com.infy.taskmsystem.task.dto.TaskSummaryDTO;

public interface TaskSummaryQueries {
	TaskSummaryDTO summaryForUser(Long userId);
}