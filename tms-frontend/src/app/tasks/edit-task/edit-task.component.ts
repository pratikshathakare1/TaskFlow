import {
  Component,
  OnInit,
  AfterViewInit,
  OnDestroy,
  ElementRef,
  ViewChild,
  Renderer2,
  NgZone,
  inject,
  signal
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { fromEvent, Subject } from 'rxjs';
import { debounceTime, takeUntil } from 'rxjs/operators';

import { TaskService, TaskResponse } from '../../services/task.service';
import { TaskCommentsComponent } from '../comments/task-comments.component';
import { TaskAssignComponent } from '../assign/task-assign.component';
import { TaskPriority } from '../../models/task-priority.enum';
import { TaskAttachment } from '../../models/task.model';
import { SubtasksComponent } from '../subtasks/subtasks.component';
import { TimeTrackingComponent } from '../time-tracking/time-tracking.component';

@Component({
  standalone: true,
  selector: 'app-edit-task',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    TaskCommentsComponent,
    TaskAssignComponent,
    SubtasksComponent,
    TimeTrackingComponent
  ],
  templateUrl: './edit-task.component.html',
  styleUrls: ['./edit-task.component.css']
})
export class EditTaskComponent implements OnInit, AfterViewInit, OnDestroy {

  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private taskService = inject(TaskService);
  private renderer = inject(Renderer2);
  private zone = inject(NgZone);

  /* ============ Layout refs ============ */
  @ViewChild('leftCol', { static: true }) leftCol!: ElementRef<HTMLElement>;
  @ViewChild('rightCard', { static: true }) rightCard!: ElementRef<HTMLElement>;
  private ro?: ResizeObserver;
  private destroy$ = new Subject<void>();

  /* ============ State ============ */
  submitting = signal(false);
  serverError = signal<string | null>(null);
  loading = signal(true);

  taskId!: number;
  task!: TaskResponse;
  subtaskCount = 0;
  statusOptions = ['TODO', 'IN_PROGRESS', 'DONE'] as const;
  readonly TaskPriority = TaskPriority;
  readonly MAX_FILES = 5;

  ownerName: string | null = null;

  /** ✅ Attachment state */
  existingAttachments: TaskAttachment[] = [];
  selectedFiles: File[] = [];

  form = this.fb.group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    description: [''],
    dueDate: ['', [Validators.required]],
    status: ['TODO', [Validators.required]],
    priority: [TaskPriority.MEDIUM, [Validators.required]]
  });

  /* ============ Lifecycle ============ */

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!id) {
      this.serverError.set('Invalid task id.');
      this.loading.set(false);
      return;
    }
    this.taskId = id;

    this.taskService.getTask(id).subscribe({
      next: (t: TaskResponse) => {
        this.task = t;
        this.existingAttachments = t.attachments ?? [];
        this.ownerName = t.ownerName ?? null;

        this.form.patchValue({
          title: t.title,
          description: t.description || '',
          dueDate: t.dueDate,
          status: t.status,
          priority: t.priority ?? TaskPriority.MEDIUM
        });

        this.loading.set(false);
        queueMicrotask(() => this.syncHeights());
      },
      error: (err) => {
        this.serverError.set(err?.error?.error || 'Could not load task.');
        this.loading.set(false);
        queueMicrotask(() => this.syncHeights());
      }
    });
  }

  ngAfterViewInit(): void {
    this.zone.runOutsideAngular(() => {
      requestAnimationFrame(() => this.syncHeights());

      this.ro = new ResizeObserver(() => this.syncHeights());
      this.ro.observe(this.leftCol.nativeElement);

      fromEvent(window, 'resize')
        .pipe(debounceTime(50), takeUntil(this.destroy$))
        .subscribe(() => this.syncHeights());
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    if (this.ro) this.ro.disconnect();
  }

  /* ============ Attachments ============ */

  onFilesSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (!input.files) return;

    for (const f of Array.from(input.files)) {
      if (this.selectedFiles.length + this.existingAttachments.length >= this.MAX_FILES) break;
      this.selectedFiles.push(f);
    }
    input.value = '';
    this.syncHeights();
  }

  removeSelectedFile(i: number) {
    this.selectedFiles.splice(i, 1);
    this.syncHeights();
  }

  removeExistingAttachment(att: TaskAttachment) {
    if (!confirm(`Remove "${att.originalFilename}"?`)) return;

    this.taskService.deleteAttachment(att.id).subscribe(() => {
      this.existingAttachments =
        this.existingAttachments.filter(a => a.id !== att.id);
      this.syncHeights();
    });
  }

  downloadAttachment(att: TaskAttachment) {
    this.taskService.downloadAttachment(att.id).subscribe(blob => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = att.originalFilename;
      a.click();
      window.URL.revokeObjectURL(url);
    });
  }

  /* ============ Save / Delete ============ */

  save() {
    if (this.form.invalid) return;
    this.submitting.set(true);

    const v = this.form.value;

    this.taskService.updateTask(this.taskId, {
      title: v.title!,
      description: v.description || null,
      dueDate: v.dueDate!,
      status: v.status as any,
      priority: v.priority ?? TaskPriority.MEDIUM
    }).subscribe({
      next: () => {
        if (this.selectedFiles.length > 0) {
          this.taskService
            .addAttachments(this.taskId, this.selectedFiles)
            .subscribe(() => {
              this.router.navigate(['/dashboard'], { state: { flash: 'updated' } });
            });
        } else {
          this.router.navigate(['/dashboard'], { state: { flash: 'updated' } });
        }
      },
      error: (err) => {
        this.serverError.set(err?.error?.error || 'Could not update task.');
        this.submitting.set(false);
        this.syncHeights();
      }
    });
  }

  delete() {
    if (!confirm('Are you sure you want to delete this task?')) return;
    this.submitting.set(true);

    this.taskService.deleteTask(this.taskId).subscribe({
      next: () => this.router.navigate(['/dashboard'], { state: { flash: 'deleted' } }),
      error: (err) => {
        this.serverError.set(err?.error?.error || 'Could not delete task.');
        this.submitting.set(false);
        this.syncHeights();
      }
    });
  }

  /* ============ Height syncing ============ */

  private syncHeights(): void {
    try {
      const leftRect = this.leftCol.nativeElement.getBoundingClientRect();
      const h = Math.round(leftRect.height);
      this.renderer.setStyle(this.rightCard.nativeElement, 'height', `${h}px`);
      this.renderer.setStyle(this.rightCard.nativeElement, 'max-height', `${h}px`);
      this.renderer.setStyle(this.rightCard.nativeElement, 'overflow', 'hidden');
      this.renderer.setStyle(this.rightCard.nativeElement, 'display', 'flex');
      this.renderer.setStyle(this.rightCard.nativeElement, 'flexDirection', 'column');
    } catch { }
  }
}