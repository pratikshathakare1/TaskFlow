import { Component, OnInit, inject, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';

import { AlertsService, DueAlert } from '../../services/alerts.service';
import { TaskService, TaskResponse } from '../../services/task.service';

type BucketKey = 'OVERDUE' | 'TODAY' | 'SOON' | 'DONE';

@Component({
  standalone: true,
  selector: 'app-due-date-alerts',
  imports: [CommonModule, RouterLink],
  templateUrl: './due-date-alerts.component.html',
  styleUrls: ['./due-date-alerts.component.css']
})
export class DueDateAlertsComponent implements OnInit {
  private alertsApi = inject(AlertsService);
  private tasksApi  = inject(TaskService);
  private router    = inject(Router);

  loading = signal(true);
  error   = signal<string | null>(null);

  alerts = signal<DueAlert[]>([]);      // OVERDUE / TODAY / SOON
  done   = signal<TaskResponse[]>([]);  // DONE from TaskService

  readonly columns: { key: BucketKey; title: string }[] = [
    { key: 'OVERDUE', title: 'OVERDUE' },
    { key: 'TODAY',   title: 'DUE TODAY' },
    { key: 'SOON',    title: 'UPCOMING' },
    { key: 'DONE',    title: 'DONE' }
  ];

  items = computed(() => {
    const over = this.alerts().filter(a => a.bucket === 'OVERDUE');
    const tod  = this.alerts().filter(a => a.bucket === 'TODAY');
    const soon = this.alerts().filter(a => a.bucket === 'SOON');
    const done = this.done()
      .filter(t => t.status === 'DONE')
      .map<DueAlert>(t => ({
        id: t.id,
        title: t.title,
        status: 'DONE',
        priority: (t.priority as any) ?? 'MEDIUM',
        dueDate: (t.dueDate as any) ?? '',
        bucket: 'DONE'
      }));
    return { OVERDUE: over, TODAY: tod, SOON: soon, DONE: done };
  });

  ngOnInit(): void {
    this.loading.set(true);
    this.error.set(null);

    let pending = 2;
    const doneOne = () => { if (--pending === 0) this.loading.set(false); };

    this.alertsApi.getDueAlerts(3).subscribe({
      next: list => { this.alerts.set(list ?? []); doneOne(); },
      error: _ => { this.error.set('Could not load alerts.'); doneOne(); }
    });

    this.tasksApi.getTasks('all').subscribe({
      next: list => { this.done.set(list ?? []); doneOne(); },
      error: _ => { doneOne(); }
    });
  }

  /** Back button handler */
  goBack(): void {
    // Prefer going back to dashboard
    this.router.navigate(['/dashboard']);
  }

  priorityBadgeClass(p?: string | null) {
    switch ((p || '').toUpperCase()) {
      case 'HIGH':   return 'badge text-bg-danger';
      case 'LOW':    return 'badge text-bg-success';
      case 'MEDIUM':
      default:       return 'badge text-bg-warning text-dark';
    }
  }
  statusBadgeClass(s?: string | null) {
    switch ((s || '').toUpperCase()) {
      case 'IN_PROGRESS': return 'badge bg-warning text-dark';
      case 'DONE':        return 'badge bg-success';
      default:            return 'badge bg-secondary';
    }
  }
}
