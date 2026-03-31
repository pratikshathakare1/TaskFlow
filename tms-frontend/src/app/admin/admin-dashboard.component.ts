import { Component, OnInit, AfterViewInit, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, ActivatedRoute, Router } from '@angular/router';
import { map, distinctUntilChanged } from 'rxjs';
// ❌ REMOVED: import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AdminService, AdminUser } from './services/admin.service';

type Role = 'ADMIN' | 'MANAGER' | 'MEMBER' | 'VIEWER';

@Component({
  standalone: true,
  selector: 'app-admin-dashboard',
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css'],
})
export class AdminDashboardComponent implements OnInit, AfterViewInit {

  private api    = inject(AdminService);
  private route  = inject(ActivatedRoute);
  private router = inject(Router);

  loading = signal(true);
  error   = signal<string | null>(null);

  users        = signal<AdminUser[]>([]);
  query        = signal('');
  filterRole   = signal<'' | Role>('');
  filterStatus = signal<'active' | 'inactive' | 'all'>('active');

  private navNudge = 0;
  private reqToken = 0;

  filtered = computed(() => {
    const q = this.query().toLowerCase().trim();
    const list = this.users();
    if (!q) return list;
    return list.filter(u =>
      u.fullName.toLowerCase().includes(q) ||
      u.email.toLowerCase().includes(q)
    );
  });

  stats = computed(() => {
    const all = this.users();
    return {
      total:       all.length,
      admins:      all.filter(x => x.role === 'ADMIN').length,
      managers:    all.filter(x => x.role === 'MANAGER').length,
      deactivated: all.filter(x => !x.active).length,
    };
  });

  ngOnInit(): void {}

  ngAfterViewInit(): void {
    queueMicrotask(() => {
      const snap   = this.route.snapshot.queryParamMap;
      const role   = (snap.get('role')   ?? '') as '' | Role;
      const status = (snap.get('status') ?? 'active') as 'active' | 'inactive' | 'all';
      this.filterRole.set(role);
      this.filterStatus.set(status);
      this.loadUsers(role, status);

      this.route.queryParamMap
        .pipe(
          map(q => ({
            role:   (q.get('role')   ?? '') as '' | Role,
            status: (q.get('status') ?? 'active') as 'active' | 'inactive' | 'all',
            r:      q.get('_r') ?? ''
          })),
          distinctUntilChanged(
            (a, b) => a.role === b.role && a.status === b.status && a.r === b.r
          )
          // ✅ FIX: removed takeUntilDestroyed()
        )
        .subscribe(({ role, status }) => {
          this.filterRole.set(role);
          this.filterStatus.set(status);
          this.loadUsers(role, status);
        });
    });
  }

  private loadUsers(role: '' | Role, status: 'active' | 'inactive' | 'all'): void {
    this.loading.set(true);
    const myToken = ++this.reqToken;

    this.api.getAllUsers(role, status).subscribe({
      next: res => {
        if (myToken !== this.reqToken) return;
        this.users.set([...(res ?? [])]);
        this.loading.set(false);
      },
      error: err => {
        if (myToken !== this.reqToken) return;
        this.error.set(err?.error?.error || 'Failed to load users');
        this.loading.set(false);
      },
    });
  }

  applyRole(role: '' | Role): void {
    const status = this.filterStatus();
    this.filterRole.set(role);
    this.loadUsers(role, status);

    this.navNudge = (this.navNudge + 1) % 2;
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { role: role || '', status, _r: this.navNudge },
      queryParamsHandling: 'merge',
      replaceUrl: true
    });
  }

  applyStatus(status: 'active' | 'inactive' | 'all'): void {
    const role = this.filterRole();
    this.filterStatus.set(status);
    this.loadUsers(role, status);

    this.navNudge = (this.navNudge + 1) % 2;
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { role: role || '', status, _r: this.navNudge },
      queryParamsHandling: 'merge',
      replaceUrl: true
    });
  }

  onRoleSelect(u: AdminUser, ev: Event): void {
    const newRole = (ev.target as HTMLSelectElement).value as Role;
    this.api.updateRole(u.id, newRole).subscribe({
      next: () => {
        this.users.set(this.users().map(x =>
          x.id === u.id ? { ...x, role: newRole } : x
        ));
      },
      error: err => this.error.set(err?.error || 'Failed to update role'),
    });
  }

  toggleStatus(u: AdminUser): void {
    const newStatus = !u.active;
    this.api.updateStatus(u.id, newStatus).subscribe({
      next: () => {
        this.users.set(this.users().map(x =>
          x.id === u.id ? { ...x, active: newStatus } : x
        ));
        if (this.filterStatus() === 'active' && !newStatus) {
          this.users.set(this.users().filter(x => x.id !== u.id));
        }
        if (this.filterStatus() === 'inactive' && newStatus) {
          this.users.set(this.users().filter(x => x.id !== u.id));
        }
      },
      error: err => this.error.set(err?.error || 'Failed to update status'),
    });
  }

  deleteUser(u: AdminUser): void {
    if (!confirm(`Delete ${u.fullName}? This will deactivate the account.`)) return;
    this.api.deleteUser(u.id).subscribe({
      next: () => {
        this.users.set(this.users().filter(x => x.id !== u.id));
      },
      error: err => {
        const msg = err?.error?.message || err?.error || 'Could not deactivate user.';
        this.error.set(msg);
      },
    });
  }

  trackById(_i: number, item: AdminUser) { return item.id; }
}