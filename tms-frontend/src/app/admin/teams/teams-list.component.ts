import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import {
  TeamsService,
  TeamResponse,
  TeamMemberView,
  UserLite,
  TeamRole
} from '../services/teams.service';
import { Subject, debounceTime, distinctUntilChanged } from 'rxjs';

@Component({
  standalone: true,
  selector: 'app-teams-list',
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './teams-list.component.html',
  styleUrls: ['./teams-list.component.css']
})
export class TeamsListComponent implements OnInit {

  private api = inject(TeamsService);
  private router = inject(Router);

  loading = signal(true);
  error = signal<string | null>(null);
  teams = signal<TeamResponse[]>([]);
  selectedTeam = signal<TeamResponse | null>(null);

  /* ========= EDIT STATE ========= */
  editingTeamId = signal<number | null>(null);
  editName = signal('');
  editDesc = signal('');
  editManager: UserLite | null = null;
  editLead: UserLite | null = null;
  savingEdit = signal(false);

  /* ========= SEARCH ========= */
  search$ = new Subject<string>();
  searching = signal(false);
  results = signal<UserLite[]>([]);

  /* ========= ADD MEMBER ========= */
  addRole: TeamRole = 'MEMBER';
  addingMember = signal(false);

  /* ========= STATS ========= */
  myTeamsCount = computed(() => this.teams().length);
  totalMembers = computed(() =>
    this.teams().reduce((acc, t) => acc + (t.members?.length || 0), 0)
  );
  activeTasks = computed(() => 0);

  ngOnInit(): void {
    this.refresh();

    this.search$
      .pipe(debounceTime(250), distinctUntilChanged())
      .subscribe(q => {
        if (!q || q.trim().length < 2) {
          this.results.set([]);
          return;
        }
        this.searching.set(true);
        this.api.searchUsers(q.trim()).subscribe({
          next: list => {
            this.results.set(list);
            this.searching.set(false);
          },
          error: _ => {
            this.results.set([]);
            this.searching.set(false);
          }
        });
      });
  }

  refresh(): void {
    this.loading.set(true);
    this.api.listTeams().subscribe({
      next: list => {
        this.teams.set(list);
        this.loading.set(false);
      },
      error: err => {
        this.error.set(err?.error || 'Failed to load teams');
        this.loading.set(false);
      }
    });
  }

  viewTeamInline(id: number): void {
    this.api.getTeam(id).subscribe({
      next: t => this.selectedTeam.set(t),
      error: err => this.error.set(err?.error || 'Failed to load team')
    });
  }

  /* ========= EDIT ========= */
  openEdit(t: TeamResponse): void {
    this.editingTeamId.set(t.id);
    this.editName.set(t.name);
    this.editDesc.set(t.description || '');

    const m = t.members.find(mm => mm.role === 'MANAGER');
    const l = t.members.find(mm => mm.role === 'LEAD');

    this.editManager = m
      ? {
          id: m.userId,
          fullName: m.fullName,
          email: m.email,
          role: 'MANAGER'     // ✅ FIX
        }
      : null;

    this.editLead = l
      ? {
          id: l.userId,
          fullName: l.fullName,
          email: l.email,
          role: 'MEMBER'      // ✅ FIX
        }
      : null;

    this.results.set([]);
  }

  cancelEdit(): void {
    this.editingTeamId.set(null);
    this.editManager = null;
    this.editLead = null;
    this.results.set([]);
  }

  pickEditManager(u: UserLite): void {
    this.editManager = u;
  }

  pickEditLead(u: UserLite): void {
    this.editLead = u;
  }

  saveEdit(): void {
    const id = this.editingTeamId();
    if (!id) return;

    this.savingEdit.set(true);

    this.api.updateTeam(id, {
      name: this.editName().trim(),
      description: this.editDesc().trim(),
      managerId: this.editManager?.id ?? null,
      leadId: this.editLead?.id ?? null
    }).subscribe({
      next: () => {
        this.savingEdit.set(false);
        this.cancelEdit();
        this.refresh();
        if (this.selectedTeam()?.id === id) {
          this.viewTeamInline(id);
        }
      },
      error: err => {
        this.savingEdit.set(false);
        this.error.set(err?.error?.message || err?.error || 'Failed to update team');
      }
    });
  }

  /* ========= ADD / REMOVE MEMBER ========= */
  addMember(u: UserLite): void {
    const team = this.selectedTeam();
    if (!team) return;

    this.addingMember.set(true);
    this.api.upsertMember(team.id, u.id, this.addRole).subscribe({
      next: () => {
        this.addingMember.set(false);
        this.results.set([]);
        this.viewTeamInline(team.id);
        this.refresh();
      },
      error: err => {
        this.addingMember.set(false);
        this.error.set(err?.error?.message || err?.error || 'Failed to add member');
      }
    });
  }

  removeMember(userId: number): void {
    const team = this.selectedTeam();
    if (!team) return;
    if (!confirm('Remove this member from the team?')) return;

    this.api.removeMember(team.id, userId).subscribe({
      next: () => {
        this.viewTeamInline(team.id);
        this.refresh();
      },
      error: err => {
        this.error.set(err?.error?.message || err?.error || 'Failed to remove member');
      }
    });
  }

  /* ========= DELETE TEAM ========= */
  deleteTeam(id: number): void {
    if (!confirm('Delete this team? (It will be deactivated)')) return;

    this.api.deleteTeam(id).subscribe({
      next: () => {
        if (this.selectedTeam()?.id === id) this.selectedTeam.set(null);
        if (this.editingTeamId() === id) this.cancelEdit();
        this.refresh();
      },
      error: err => {
        this.error.set(err?.error?.message || err?.error || 'Failed to delete team');
      }
    });
  }

  managerName(t: TeamResponse): string {
    const m = t.members.find(mm => mm.role === 'MANAGER');
    return m?.fullName ?? '—';
  }
}