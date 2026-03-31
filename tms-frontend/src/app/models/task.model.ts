import { TaskPriority } from './task-priority.enum';

/* ===========================
   Attachment model
   =========================== */
export interface TaskAttachment {
  id: number;
  originalFilename: string;
  contentType: string;
  fileSize: number;
}

/* ===========================
   Task response model
   =========================== */
export interface Task {
  id: number;
  title: string;
  description?: string;
  dueDate: string;  // ISO date (yyyy-MM-dd)
  status: 'TODO' | 'IN_PROGRESS' | 'DONE';
  priority: TaskPriority;

  // ✅ NEW: attachments returned from backend
  attachments?: TaskAttachment[];

  // (optional, future)
  // assigneeIds?: number[];
  // ownerId?: number;
  // ownerName?: string;
}

/* ===========================
   Create request
   =========================== */
export interface TaskCreateRequest {
  title: string;
  description?: string;
  dueDate: string;
  status?: 'TODO' | 'IN_PROGRESS' | 'DONE';
  priority?: TaskPriority;
}

/* ===========================
   Update request
   =========================== */
export interface TaskUpdateRequest {
  title?: string;
  description?: string;
  dueDate?: string;
  status?: 'TODO' | 'IN_PROGRESS' | 'DONE';
  priority?: TaskPriority;
}
