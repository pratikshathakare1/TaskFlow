import { Component, inject, signal, OnInit, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { TeamsService, UserLite } from './services/teams.service';

@Component({
  standalone: true,
  selector: 'app-team-create',
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './team-create.component.html',
  styleUrls: ['./team-create.component.css']
})
export class TeamCreateComponent implements OnInit {

  private api = inject(TeamsService);
  private router = inject(Router);

  /* ========================
     FORM STATE
     ======================== */
  name = signal('');
  description = signal('');

  managerId = signal<number | null>(null);
  leadId = signal<number | null>(null);
  memberIds = signal<number[]>([]);

  /* ========================
     USERS DATA (LOADED ONCE)
     ======================== */
  users = signal<UserLite[]>([]);
  loadingUsers = signal(true);

  /* ✅ ✅ ✅ ROLE‑BASED USER GROUPS (THIS WAS MISSING) ✅ ✅ ✅ */

  /** Only users with MANAGER role */
  managers = computed(() =>
    this.users().filter(u => u.role === 'MANAGER')
  );

  /** Only users with MEMBER role */
  membersOnly = computed(() =>
    this.users().filter(u => u.role === 'MEMBER')
  );

  /* ========================
     UI STATE
     ======================== */
  error = signal<string | null>(null);
  saving = signal(false);
  flash = signal<string | null>(null);

  /* ========================
     INIT
     ======================== */
  ngOnInit(): void {
    // ✅ Load ALL users once (no search API)
    this.api.getAllUsersMinimal().subscribe({
      next: list => {
        this.users.set(list);
        this.loadingUsers.set(false);
      },
      error: _ => {
        this.error.set('Failed to load users');
        this.loadingUsers.set(false);
      }
    });
  }

  /* ========================
     SUBMIT
     ======================== */
  submit(): void {
    this.error.set(null);

    if (!this.name().trim()) {
      this.error.set('Team name is required');
      return;
    }

    const payload = {
      name: this.name().trim(),
      description: this.description().trim() || null,
      managerId: this.managerId(),
      leadId: this.leadId(),
      memberIds: this.memberIds()
    };

    this.saving.set(true);

    this.api.createTeam(payload).subscribe({
      next: team => {
        this.saving.set(false);
        this.flash.set(`Team "${team.name}" created successfully`);
        this.router.navigate(['/admin/teams'], {
          state: { flash: this.flash() }
        });
      },
      error: err => {
        this.saving.set(false);
        this.error.set(
          err?.error?.message ||
          err?.error ||
          'Failed to create team'
        );
      }
    });
  }

  /* ========================
     CANCEL
     ======================== */
  cancel(): void {
    this.router.navigate(['/admin/teams']);
  }
}
