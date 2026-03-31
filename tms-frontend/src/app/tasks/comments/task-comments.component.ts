import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CommentService } from '../../services/comment.service';
import { CommentResponse } from '../../services/models/comment.model';

@Component({
  selector: 'app-task-comments',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './task-comments.component.html',
  styleUrls: ['./task-comments.component.css'],
})
export class TaskCommentsComponent implements OnInit {
  @Input({ required: true }) taskId!: number;

  private commentService = inject(CommentService);

  // Signals for collection/state
  comments = signal<CommentResponse[]>([]);
  loading  = signal<boolean>(false);
  error    = signal<string | null>(null);
  editingId = signal<number | null>(null);

  // ngModel fields
  newContent: string = '';
  editBuffer: string = '';

  ngOnInit(): void {
    this.load();
  }

  /** Keep newest first (DESC) */
  private sortNewestFirst(list: CommentResponse[]): CommentResponse[] {
    return [...list].sort((a, b) => {
      const tb = new Date(b.createdAt as any).getTime() || 0;
      const ta = new Date(a.createdAt as any).getTime() || 0;
      return tb - ta;
    });
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.commentService.list(this.taskId).subscribe({
      next: (res) => {
        this.comments.set(this.sortNewestFirst(res));
        this.loading.set(false);
      },
      error: (err) => {
        const msg = err?.error?.error || err?.error?.message || err?.message || 'Failed to load comments.';
        this.error.set(msg);
        this.loading.set(false);
      }
    });
  }

  add(): void {
    const content = this.newContent.trim();
    if (!content) return;

    this.commentService.create(this.taskId, { content }).subscribe({
      next: (created) => {
        // Prepend so newest stays on top
        this.comments.update(arr => [created, ...arr]);
        this.newContent = '';
        this.error.set(null);
      },
      error: (err) => {
        const msg = err?.error?.error || err?.error?.message || err?.message || 'Failed to add comment.';
        this.error.set(msg);
      }
    });
  }

  beginEdit(c: CommentResponse): void {
    if (!c.editable) return;
    this.editingId.set(c.id);
    this.editBuffer = c.content;
  }

  cancelEdit(): void {
    this.editingId.set(null);
    this.editBuffer = '';
  }

  saveEdit(c: CommentResponse): void {
    const content = this.editBuffer.trim();
    if (!content) return;

    this.commentService.update(this.taskId, c.id, { content }).subscribe({
      next: (updated) => {
        this.comments.update(arr => arr.map(x => x.id === updated.id ? updated : x));
        this.cancelEdit();
        this.error.set(null);
      },
      error: (err) => {
        const msg = err?.error?.error || err?.error?.message || err?.message || 'Failed to update comment.';
        this.error.set(msg);
      }
    });
  }

  remove(c: CommentResponse): void {
    if (!c.editable) return;               // quick permission check
    if (!confirm('Delete this comment?')) return;

    this.commentService.delete(this.taskId, c.id).subscribe({
      next: () => {
        this.comments.update(arr => arr.filter(x => x.id !== c.id));
        this.error.set(null);
      },
      error: (err) => {
        const msg = err?.error?.error || err?.error?.message || err?.message || 'Failed to delete comment.';
        this.error.set(msg);
      }
    });
  }

  trackById = (_: number, c: CommentResponse) => c.id;
}