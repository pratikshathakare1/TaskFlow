import { Component, OnInit, ViewChild, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';

import { TaskService, TaskResponse } from '../../services/task.service';
import { TaskPriority } from '../../models/task-priority.enum';
import { AuthService } from '../../core/auth.service';
import { SubtaskService } from '../../services/subtask.service';

import { ActivityFeedComponent } from '../activity-feed/activity-feed.component';
import { AnalyticsPanelComponent } from '../analytics-panel/analytics-panel.component';

type Tab = 'ALL' | 'TODO' | 'IN_PROGRESS' | 'DONE' | 'ASSIGNED';

@Component({
  standalone: true,
  selector: 'app-dashboard',
  imports: [CommonModule, RouterLink, ActivityFeedComponent, AnalyticsPanelComponent],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {

  private api     = inject(TaskService);
  private router  = inject(Router);
  private auth    = inject(AuthService);
  private subtask = inject(SubtaskService);

  readonly isAdmin = computed(() =>
    this.auth.getCurrentUser()?.role === 'ADMIN'
  );

  /** Toggle analytics panel from toolbar */
  @ViewChild(AnalyticsPanelComponent)
  analyticsPanel?: AnalyticsPanelComponent;

  /** Access the feed so the header Refresh button can trigger it */
  @ViewChild(ActivityFeedComponent)
  private feed?: ActivityFeedComponent;

  // ----- UI/data state
  loading = signal(true);
  error   = signal<string | null>(null);
  flash   = signal<string | null>(null);
  private flashTimeoutId: any;

  tasks   = signal<TaskResponse[]>([]);
  search  = signal<string>('');
  activeTab = signal<Tab>('ALL');
  sortByPriority = signal<boolean>(false);

  // ----- Derived counts
  totalCount      = computed(() => this.tasks().length);
  todoCount       = computed(() => this.tasks().filter(t => t.status === 'TODO').length);
  inProgressCount = computed(() => this.tasks().filter(t => t.status === 'IN_PROGRESS').length);
  doneCount       = computed(() => this.tasks().filter(t => t.status === 'DONE').length);

  ngOnInit(): void {
    const { state } = history as any;
    if (state?.flash === 'created') this.setFlash('Task created successfully.');
    if (state?.flash === 'updated') this.setFlash('Task updated successfully.');
    if (state?.flash === 'deleted') this.setFlash('Task deleted.');

    this.api.getTasks('all').subscribe({
      next: list => {
        // ✅ Attach tasks
        this.tasks.set(list);
        this.loading.set(false);

        // ✅ Load subtask summaries for dashboard progress bar
        list.forEach(task => {
          this.subtask.getSummary(task.id).subscribe(summary => {
            (task as any).subtaskSummary = summary;
          });
        });
      },
      error: err => {
        this.error.set(err?.error?.error || 'Could not load tasks.');
        this.loading.set(false);
      }
    });
  }

  // ----- Toolbar actions
  setTab(tab: Tab) { this.activeTab.set(tab); }
  onSearch(v: string) { this.search.set(v); }
  toggleSortByPriority() { this.sortByPriority.set(!this.sortByPriority()); }

  toggleAnalyticsFromDashboard(): void {
    this.analyticsPanel?.toggle();
  }
  get analyticsOpen(): boolean {
    return !!this.analyticsPanel?.expanded?.();
  }

  goBackToAdmin(): void {
    this.router.navigate(['/admin']);
  }

  /** Navigate to Due Date Alerts */
  goToDueAlerts(): void {
    this.router.navigate(['/due-alerts']);
  }

  // ----- Activity Feed
  refreshActivity(): void {
    this.feed?.refresh?.();
  }

  // ----- Task actions
  createTask() { this.router.navigate(['/tasks/new']); }
  editTask(id: number) { this.router.navigate(['/tasks', id, 'edit']); }

  deleteTask(id: number) {
    if (!confirm('Are you sure you want to delete this task?')) return;
    this.api.deleteTask(id).subscribe({
      next: () => {
        this.tasks.set(this.tasks().filter(t => t.id !== id));
        this.setFlash('Task deleted.');
      },
      error: err => this.setFlash(err?.error?.error || 'Could not delete task.')
    });
  }

  // ----- Helpers
  private meId(): number | null {
    return this.auth.getCurrentUserId();
  }

  isAssignedToMe(t: TaskResponse): boolean {
    const myId = this.meId();
    if (!myId) return false;
    if (Array.isArray(t.assigneeIds)) return t.assigneeIds.includes(myId);
    if (Array.isArray((t as any).assignees))
      return (t as any).assignees.some((a: any) => a.id === myId);
    if ((t as any).assignee) return (t as any).assignee.id === myId;
    return false;
  }

  assignedByText(t: TaskResponse): string | null {
    if (!this.isAssignedToMe(t)) return null;
    return (t as any).ownerName
      ? `Assigned by ${(t as any).ownerName}`
      : null;
  }

  private statusRank(s: string): number {
    switch (s) {
      case 'TODO': return 0;
      case 'IN_PROGRESS': return 1;
      case 'DONE': return 2;
      default: return 3;
    }
  }

  private priorityRank(p: TaskPriority | string | undefined | null): number {
    if (p === 'HIGH') return 0;
    if (p === 'MEDIUM') return 1;
    return 2;
  }

  filtered = computed(() => {
    const q = this.search().trim().toLowerCase();
    const tab = this.activeTab();

    let arr = this.tasks()
      .filter(t => {
        if (tab === 'ALL') return true;
        if (tab === 'ASSIGNED') return this.isAssignedToMe(t);
        return t.status === tab;
      })
      .filter(t =>
        !q ||
        t.title.toLowerCase().includes(q) ||
        (t.description || '').toLowerCase().includes(q)
      );

    if (this.sortByPriority()) {
      arr = arr.slice().sort((a, b) => {
        const sr = this.statusRank(a.status) - this.statusRank(b.status);
        if (sr !== 0) return sr;
        const pr1 = this.priorityRank(a.priority);
        const pr2 = this.priorityRank(b.priority);
        if (pr1 !== pr2) return pr1 - pr2;
        return (a.dueDate || '').localeCompare(b.dueDate || '');
      });
    }
    return arr;
  });

  setFlash(msg: string) {
    this.flash.set(msg);
    clearTimeout(this.flashTimeoutId);
    this.flashTimeoutId = setTimeout(() => this.flash.set(null), 4000);
  }

  clearFlash() {
    this.flash.set(null);
    clearTimeout(this.flashTimeoutId);
  }

  statusBadgeClass(status: string) {
    switch (status) {
      case 'IN_PROGRESS': return 'badge bg-warning text-dark';
      case 'DONE': return 'badge bg-success';
      default: return 'badge bg-secondary';
    }
  }

  priorityBadgeClass(priority: TaskPriority | string | undefined | null) {
    switch (priority) {
      case 'HIGH': return 'badge text-bg-danger';
      case 'MEDIUM': return 'badge text-bg-warning text-dark';
      case 'LOW': return 'badge text-bg-success';
      default: return 'badge text-bg-light';
    }
  }

  cardBorderClass(status: string) {
    switch (status) {
      case 'IN_PROGRESS': return 'tf-task-border-progress';
      case 'DONE': return 'tf-task-border-done';
      default: return 'tf-task-border-todo';
    }
  }

  aBucket(t: TaskResponse): 'OVERDUE' | 'TODAY' | 'SOON' | null {
    if (!t?.dueDate) return null;
    if (t.status === 'DONE') return null;

    const today = new Date();
    today.setHours(0, 0, 0, 0);

    const due = new Date(t.dueDate as any);
    due.setHours(0, 0, 0, 0);

    if (due < today) return 'OVERDUE';
    if (due.getTime() === today.getTime()) return 'TODAY';

    const soon = new Date(today);
    soon.setDate(today.getDate() + 3);
    if (due > today && due <= soon) return 'SOON';

    return null;
  }
}