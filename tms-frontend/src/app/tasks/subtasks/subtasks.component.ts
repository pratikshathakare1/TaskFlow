import {
  Component,
  Input,
  OnInit,
  Output,
  EventEmitter,
  ChangeDetectorRef
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { SubtaskService } from '../../services/subtask.service';
import { AuthService } from '../../core/auth.service';
import { Subtask } from '../../models/subtask.model';

@Component({
  selector: 'app-subtasks',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './subtasks.component.html',
  styleUrls: ['./subtasks.component.css']
})
export class SubtasksComponent implements OnInit {

  @Input() taskId!: number;

  /** Emit total count to parent (EditTaskComponent) */
  @Output() countChange = new EventEmitter<number>();

  subtasks: Subtask[] = [];
  newTitle = '';

  completedCount = 0;
  progressPercent = 0;

  isViewer = false;

  constructor(
    private subtaskService: SubtaskService,
    private auth: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.isViewer = this.auth.getCurrentUser()?.role === 'VIEWER';
    this.reload();
  }

  /* ===================== RELOAD (KEY FIX) ===================== */

  private reload(): void {
    if (!this.taskId) return;

    this.subtaskService.getSubtasks(this.taskId).subscribe({
      next: list => {
        this.subtasks = list;
        this.recalculate();
        this.cdr.detectChanges(); // ✅ FORCE UI UPDATE
      },
      error: err => console.error('Failed to load subtasks', err)
    });
  }

  /* ===================== CREATE ===================== */

  addSubtask(): void {
    const title = this.newTitle.trim();
    if (!title || this.isViewer) return;

    this.subtaskService.createSubtask(this.taskId, title).subscribe({
      next: () => {
        this.newTitle = '';
        this.reload(); // ✅ ALWAYS reload
      },
      error: err => console.error('Failed to create subtask', err)
    });
  }

  /* ===================== TOGGLE ===================== */

  toggle(subtask: Subtask): void {
    if (this.isViewer) return;

    this.subtaskService.toggleSubtask(subtask.id).subscribe({
      next: () => this.reload(), // ✅ reload
      error: err => console.error('Failed to toggle subtask', err)
    });
  }

  /* ===================== DELETE ===================== */

  delete(subtaskId: number): void {
    if (this.isViewer) return;

    this.subtaskService.deleteSubtask(subtaskId).subscribe({
      next: () => this.reload(), // ✅ reload
      error: err => console.error('Failed to delete subtask', err)
    });
  }

  /* ===================== PROGRESS + COUNT ===================== */

  private recalculate(): void {
    this.completedCount = this.subtasks.filter(s => s.isComplete).length;

    this.progressPercent =
      this.subtasks.length === 0
        ? 0
        : Math.round((this.completedCount / this.subtasks.length) * 100);

    this.countChange.emit(this.subtasks.length);
  }
}