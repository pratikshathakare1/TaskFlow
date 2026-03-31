import { Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { TaskService, TaskResponse } from '../../services/task.service';
import { TaskPriority } from '../../models/task-priority.enum';

@Component({
  standalone: true,
  selector: 'app-create-task',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './create-task.component.html'
})
export class CreateTaskComponent {

  private fb = inject(FormBuilder);
  private taskService = inject(TaskService);
  private router = inject(Router);

  submitting = signal(false);
  serverError = signal<string | null>(null);

  // Expose enum to template for the <select>
  readonly TaskPriority = TaskPriority;

  /** ✅ NEW: attachment handling */
  selectedFiles: File[] = [];
  readonly MAX_FILES = 5;

  form = this.fb.group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    description: [''],
    dueDate: ['', [Validators.required]],
    priority: [TaskPriority.MEDIUM, [Validators.required]]
  });

  /* ===========================
     Attachment handlers
     =========================== */

  onFilesSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (!input.files) return;

    for (const file of Array.from(input.files)) {
      if (this.selectedFiles.length >= this.MAX_FILES) break;
      this.selectedFiles.push(file);
    }

    // allow selecting same file again if removed
    input.value = '';
  }

  removeSelectedFile(index: number) {
    this.selectedFiles.splice(index, 1);
  }

  /* ===========================
     Submit
     =========================== */

  submit() {
    if (this.form.invalid) return;

    this.submitting.set(true);
    this.serverError.set(null);

    const req = {
      title: this.form.value.title!,
      description: this.form.value.description || null,
      dueDate: this.form.value.dueDate!,  // YYYY-MM-DD
      priority: this.form.value.priority ?? TaskPriority.MEDIUM
    };

    const create$ = this.selectedFiles.length > 0
      ? this.taskService.createTaskWithAttachments(req, this.selectedFiles)
      : this.taskService.createTask(req);

    create$.subscribe({
      next: (task: TaskResponse) => {
        this.router.navigate(
          ['/dashboard'],
          { state: { flash: 'created', task } }
        );
      },
      error: (err) => {
        this.serverError.set(
          err?.error?.error || 'Could not create task. Please try again.'
        );
        this.submitting.set(false);
      }
    });
  }

  cancel() {
    this.router.navigate(['/dashboard']);
  }
}
