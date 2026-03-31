package com.infy.taskmsystem.task;

import org.springframework.core.io.Resource;

public class TaskAttachmentDownload {

    private final String filename;
    private final String contentType;
    private final Resource resource;

    public TaskAttachmentDownload(
        String filename,
        String contentType,
        Resource resource
    ) {
        this.filename = filename;
        this.contentType = contentType;
        this.resource = resource;
    }

    public String getFilename() {
        return filename;
    }

    public String getContentType() {
        return contentType;
    }

    public Resource getResource() {
        return resource;
    }
}