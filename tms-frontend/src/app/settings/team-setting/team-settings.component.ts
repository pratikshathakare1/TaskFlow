import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { TeamsService } from '../../admin/services/teams.service';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-team-settings',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './team-settings.component.html',
})
export class TeamSettingsComponent implements OnInit {

  private teamsService = inject(TeamsService);
  private auth = inject(AuthService);

  teams = signal<any[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);

  ngOnInit(): void {
    this.loadTeams();
  }

  private loadTeams(): void {
    this.loading.set(true);
    this.teamsService.getTeams().subscribe({
      next: teams => {
        this.teams.set(teams);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Failed to load teams');
        this.loading.set(false);
      }
    });
  }

  deleteTeam(teamId: number): void {
    if (!confirm('Are you sure you want to delete this team?')) return;

    this.teamsService.deleteTeam(teamId).subscribe({
      next: () => this.loadTeams()
    });
  }

  canManage(): boolean {
    const role = this.auth.getCurrentRole();
    return role === 'ADMIN' || role === 'MANAGER';
  }
}