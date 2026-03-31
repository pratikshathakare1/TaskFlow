package com.infy.taskmsystem.task.dto;

import com.infy.taskmsystem.task.TaskAttachment;

public class TaskAttachmentDto {

    private Long id;
    private String originalFilename;
    private String contentType;
    private long fileSize;

    public TaskAttachmentDto() {}

    public TaskAttachmentDto(
        Long id,
        String originalFilename,
        String contentType,
        long fileSize
    ) {
        this.id = id;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.fileSize = fileSize;
    }

    /* ========================
       Factory Mapper
       ======================== */
    public static TaskAttachmentDto fromEntity(TaskAttachment a) {
        return new TaskAttachmentDto(
            a.getId(),
            a.getOriginalFilename(),
            a.getContentType(),
            a.getFileSize()
        );
    }

    /* ========================
       Getters
       ======================== */
    public Long getId() {
        return id;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getContentType() {
        return contentType;
    }

    public long getFileSize() {
        return fileSize;
    }
}
