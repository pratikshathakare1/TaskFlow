package com.infy.taskmsystem.task.dto;

import java.time.LocalDateTime;

public class SubtaskResponse {

    private Long id;
    private String title;
    private boolean isComplete;
    private LocalDateTime completedAt;

    public SubtaskResponse() {}

    public SubtaskResponse(Long id, String title, boolean isComplete, LocalDateTime completedAt) {
        this.id = id;
        this.title = title;
        this.isComplete = isComplete;
        this.completedAt = completedAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isComplete() {
        return isComplete;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
