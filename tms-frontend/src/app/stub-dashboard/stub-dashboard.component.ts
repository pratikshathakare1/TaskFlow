import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { TaskService, TaskResponse } from '../services/task.service';

@Component({
  standalone: true,
  selector: 'app-stub-dashboard',
  imports: [CommonModule, RouterLink],
  template: `
    <div class="container py-4">
      <div class="d-flex align-items-center justify-content-between mb-3">
        <div>
          <h1 class="h5 fw-bold mb-1">Task Dashboard</h1>
          <p class="text-muted mb-0">Your tasks</p>
        </div>
        <a class="btn btn-primary btn-sm" [routerLink]="'/tasks/new'">+ New Task</a>
      </div>

      <!-- Flash (auto-dismiss + manual close) -->
      <div *ngIf="flash()" class="alert alert-success alert-dismissible fade show" role="alert">
        {{ flash() }}
        <button type="button" class="btn-close" aria-label="Close" (click)="clearFlash()"></button>
      </div>

      <!-- Loading / Error -->
      <div *ngIf="loading()" class="alert alert-info">Loading tasks...</div>
      <div *ngIf="error()" class="alert alert-danger">{{ error() }}</div>

      <!-- Empty state -->
      <div *ngIf="!loading() && !error() && tasks().length === 0" class="alert alert-secondary">
        You have no tasks yet. Create one to get started!
      </div>

      <!-- Task grid -->
      <div class="row g-3" *ngIf="!loading() && tasks().length > 0">
        <div class="col-md-4" *ngFor="let t of tasks()">
          <div class="card shadow-sm h-100">
            <div class="card-body d-flex flex-column">
              <div class="d-flex justify-content-between align-items-start mb-2">
                <h2 class="h6 fw-semibold mb-0">{{ t.title }}</h2>
                <span class="badge" [ngClass]="statusClass(t.status)">{{ displayStatus(t.status) }}</span>
              </div>
              <p class="text-muted small" *ngIf="t.description">{{ t.description }}</p>
              <div class="mt-auto d-flex justify-content-between align-items-center">
                <span class="small text-muted">Due: {{ t.dueDate }}</span>
                <div class="btn-group btn-group-sm">
                  <a class="btn btn-outline-primary" [routerLink]="['/tasks', t.id, 'edit']">Edit</a>
                  <button type="button" class="btn btn-outline-danger" (click)="delete(t.id)">Delete</button>
                </div>
              </div>
            </div>
          </div>
        </div>        
      </div>
    </div>
  `
})
export class StubDashboardComponent implements OnInit {
  private tasksApi = inject(TaskService);
  private router = inject(Router);

  tasks = signal<TaskResponse[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  flash = signal<string | null>(null);
  private flashTimeoutId: any;

  ngOnInit(): void {
    // 1) Read navigation state (created/updated/deleted)
    const { state } = history as any;
    if (state?.flash === 'created') this.setFlash('Task created successfully.');
    if (state?.flash === 'updated') this.setFlash('Task updated successfully.');
    if (state?.flash === 'deleted') this.setFlash('Task deleted.');

    // 2) Fetch tasks for the logged-in user
    this.tasksApi.getTasks().subscribe({
      next: (list) => { this.tasks.set(list); this.loading.set(false); },
      error: (err) => { this.error.set(err?.error?.error || 'Could not load tasks.'); this.loading.set(false); }
    });
  }

  delete(id: number) {
    if (!confirm('Are you sure you want to delete this task?')) return;
    this.tasksApi.deleteTask(id).subscribe({
      next: () => {
        // remove from list locally
        this.tasks.set(this.tasks().filter(t => t.id !== id));
        this.setFlash('Task deleted.');
      },
      error: (err) => {
        this.setFlash(err?.error?.error || 'Could not delete task.');
      }
    });
  }

  statusClass(status: string) {
    switch (status) {
      case 'IN_PROGRESS': return 'bg-warning text-dark';
      case 'DONE':        return 'bg-success';
      default:            return 'bg-secondary';
    }
  }
  displayStatus(status: string) { return status.replace('_',' '); }

  setFlash(msg: string) {
    this.flash.set(msg);
    clearTimeout(this.flashTimeoutId);
    // Auto-dismiss after 4 seconds
    this.flashTimeoutId = setTimeout(() => this.flash.set(null), 4000);
  }
  clearFlash() {
    this.flash.set(null);
    clearTimeout(this.flashTimeoutId);
  }
}