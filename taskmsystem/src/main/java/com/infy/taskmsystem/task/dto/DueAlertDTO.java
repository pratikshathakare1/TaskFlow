package com.infy.taskmsystem.task.dto;

import java.time.LocalDate;

public record DueAlertDTO(Long id, String title, String status, // "TODO", "IN_PROGRESS", "DONE"
		String priority, // "HIGH","MEDIUM","LOW"
		LocalDate dueDate, String bucket // "OVERDUE" | "TODAY" | "SOON"
) {
}
