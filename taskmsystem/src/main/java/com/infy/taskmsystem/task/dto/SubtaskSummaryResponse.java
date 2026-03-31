package com.infy.taskmsystem.task.dto;

public class SubtaskSummaryResponse {

	private long total;
	private long completed;

	public SubtaskSummaryResponse(long total, long completed) {
		this.total = total;
		this.completed = completed;
	}

	public long getTotal() {
		return total;
	}

	public long getCompleted() {
		return completed;
	}
}
