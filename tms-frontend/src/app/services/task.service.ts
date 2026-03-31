import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { TaskPriority } from '../models/task-priority.enum';
import { TaskAttachment } from '../models/task.model';

/** Optional, tiny user shape for assignment display */
export interface MiniUser {
  id: number;
  fullName?: string;
  email?: string;
}

export interface TaskResponse {
  id: number;
  title: string;
  description?: string | null;
  dueDate: string;                 // YYYY-MM-DD
  status: 'TODO' | 'IN_PROGRESS' | 'DONE';
  createdAt: string;
  updatedAt: string;

  /** Priority (F-EXT-03) */
  priority?: TaskPriority;

  /** Owner/creator display */
  ownerName?: string;
  ownerId?: number;

  /** Assignee shapes (backend may vary) */
  assignees?: MiniUser[];
  assigneeIds?: number[];
  assignee?: MiniUser | null;

  /** ✅ NEW: task attachments */
  attachments?: TaskAttachment[];

  
subtaskSummary?: {
    total: number;
    completed: number;
  };

}

export interface TaskCreateRequest {
  title: string;
  description?: string | null;
  dueDate: string;          // YYYY-MM-DD
  priority?: TaskPriority;
}

export interface TaskUpdateRequest {
  title: string;
  description?: string | null;
  dueDate: string;          // YYYY-MM-DD
  status: 'TODO' | 'IN_PROGRESS' | 'DONE';
  priority?: TaskPriority;
}

@Injectable({ providedIn: 'root' })
export class TaskService {
  private http = inject(HttpClient);
  /** Relative base so Angular proxy forwards /api → backend */
  private readonly baseUrl = '/api/tasks';

  /* =====================================================
     BASIC CRUD (JSON)
     ===================================================== */

  createTask(req: TaskCreateRequest) {
    return this.http.post<TaskResponse>(this.baseUrl, req);
  }

  getTask(id: number) {
    return this.http.get<TaskResponse>(`${this.baseUrl}/${id}`);
  }

  updateTask(id: number, req: TaskUpdateRequest) {
    return this.http.put<TaskResponse>(`${this.baseUrl}/${id}`, req);
  }

  deleteTask(id: number) {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  /* =====================================================
     LISTING
     ===================================================== */

  /**
   * Fetch tasks visible to the current user.
   * scope = 'all' | 'mine' | 'assigned'
   */
  getTasks(
    scope: 'all' | 'mine' | 'assigned' = 'all',
    priority?: TaskPriority
  ) {
    let params = new HttpParams().set('scope', scope);
    if (priority) params = params.set('priority', priority);
    return this.http.get<TaskResponse[]>(this.baseUrl, { params });
  }

  /* =====================================================
     ATTACHMENTS
     ===================================================== */

  /**
   * ✅ Create task WITH attachments (multipart/form-data)
   */
  createTaskWithAttachments(
    task: TaskCreateRequest,
    files: File[]
  ) {
    const form = new FormData();
    form.append(
      'task',
      new Blob([JSON.stringify(task)], { type: 'application/json' })
    );

    files.forEach(f => form.append('files', f));

    return this.http.post<TaskResponse>(this.baseUrl, form);
  }

  /**
   * ✅ Add attachments to existing task
   */
  addAttachments(taskId: number, files: File[]) {
    const form = new FormData();
    files.forEach(f => form.append('files', f));

    return this.http.post<void>(
      `${this.baseUrl}/${taskId}/attachments`,
      form
    );
  }

  /**
   * ✅ Remove a single attachment
   */
  deleteAttachment(attachmentId: number) {
    return this.http.delete<void>(
      `${this.baseUrl}/attachments/${attachmentId}`
    );
  }

  /**
   * ✅ Download attachment
   */
  downloadAttachment(attachmentId: number) {
    return this.http.get(
      `${this.baseUrl}/attachments/${attachmentId}/download`,
      { responseType: 'blob' }
    );
  }
}