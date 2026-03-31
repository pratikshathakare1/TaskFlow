import { Component, Input, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AdminService, AdminUser } from '../services/admin.service';

@Component({
  standalone: true,
  selector: 'app-admin-user-detail',
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './admin-user-detail.component.html',
  styleUrls: ['./admin-user-detail.component.css']
})
export class AdminUserDetailComponent implements OnInit {
  @Input() user!: AdminUser;
  private api = inject(AdminService);
  private router = inject(Router);

  tab = signal<'profile'|'tasks'|'teams'>('tasks');
  loading = signal(true);
  error   = signal<string|null>(null);
  tasks   = signal<any[]>([]); // replace with your TaskResponse type

  ngOnInit(): void {
    this.loadTasks();
  }

  loadTasks(scope: 'all'|'owner'|'assigned' = 'all') {
    this.loading.set(true);
    this.api.getUserTasks(this.user.id, scope).subscribe({
      next: list => { this.tasks.set(list); this.loading.set(false); },
      error: err => { this.error.set(err?.error || 'Failed to load tasks'); this.loading.set(false); }
    });
  }

  newTaskForUser() {
    // Navigate to your Create Task page and prefill owner/assignee via query params
    this.router.navigate(['/tasks/new'], { queryParams: { ownerId: this.user.id, assigneeId: this.user.id } });
  }

  viewTask(id: number) {
    this.router.navigate(['/tasks', id, 'edit']);
  }
}