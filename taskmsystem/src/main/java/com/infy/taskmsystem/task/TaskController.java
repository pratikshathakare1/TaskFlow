package com.infy.taskmsystem.task;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.infy.taskmsystem.task.dto.TaskCreateRequest;
import com.infy.taskmsystem.task.dto.TaskResponse;
import com.infy.taskmsystem.task.dto.TaskUpdateRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private static final int MAX_ATTACHMENTS = 5;

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /* ============================================================
       CREATE TASK (JSON only) - backward compatible
       ============================================================ */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TaskResponse> create(
            @Valid @RequestBody TaskCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.create(request));
    }

    /* ============================================================
       CREATE TASK WITH ATTACHMENTS (multipart)
       ============================================================ */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TaskResponse> createWithAttachments(
            @RequestPart("task") @Valid TaskCreateRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) throws Exception {

        if (files != null && files.size() > MAX_ATTACHMENTS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Maximum 5 attachments allowed"
            );
        }

        Task task = taskService.createInternal(request);

        if (files != null) {
            for (MultipartFile file : files) {
                taskService.addAttachment(task.getId(), file);
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.get(task.getId()));
    }

    /* ============================================================
       GET TASK (includes attachments)
       ============================================================ */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.get(id));
    }

    /* ============================================================
       UPDATE TASK (JSON only)
       ============================================================ */
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TaskResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request
    ) {
        return ResponseEntity.ok(taskService.update(id, request));
    }

    /* ============================================================
       ADD ATTACHMENTS TO EXISTING TASK
       ============================================================ */
    @PostMapping(
        value = "/{id}/attachments",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Void> addAttachments(
            @PathVariable Long id,
            @RequestPart("files") List<MultipartFile> files
    ) throws Exception {

        if (files.size() > MAX_ATTACHMENTS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Maximum 5 attachments allowed"
            );
        }

        taskService.addAttachments(id, files);
        return ResponseEntity.noContent().build();
    }

    /* ============================================================
       DELETE ATTACHMENT (remove one file)
       ============================================================ */
    @DeleteMapping("/attachments/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable Long attachmentId
    ) {
        taskService.deleteAttachment(attachmentId);
        return ResponseEntity.noContent().build();
    }

    /* ============================================================
       DOWNLOAD ATTACHMENT
       ============================================================ */
    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable Long attachmentId
    ) {
        TaskAttachmentDownload dto =
                taskService.loadAttachmentAsResource(attachmentId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(dto.getContentType()))
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + dto.getFilename() + "\""
                )
                .body(dto.getResource());
    }

    /* ============================================================
       DELETE TASK
       ============================================================ */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /* ============================================================
       LIST TASKS (existing logic preserved)
       ============================================================ */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> list(
            @RequestParam(name = "scope", defaultValue = "all") String scope,
            @RequestParam(name = "priority", required = false) TaskPriority priority
    ) {
        return ResponseEntity.ok(taskService.listByScope(scope, priority));
    }
}