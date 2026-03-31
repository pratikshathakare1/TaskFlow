import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule, Router } from '@angular/router';
import { TeamsService, TeamResponse } from '../services/teams.service';

@Component({
  standalone: true,
  selector: 'app-team-detail',
  imports: [CommonModule, RouterModule],
  templateUrl: './team-detail.component.html',
  styleUrls: ['./team-detail.component.css']
})
export class TeamDetailComponent implements OnInit {
  private api = inject(TeamsService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  loading = signal(true);
  error   = signal<string | null>(null);
  team    = signal<TeamResponse | null>(null);

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.api.getTeam(id).subscribe({
      next: t => { this.team.set(t); this.loading.set(false); },
      error: err => { this.error.set(err?.error || 'Failed to load team'); this.loading.set(false); }
    });
  }

  back() { this.router.navigate(['/admin/teams']); }

  membersBy(role: string) {
    return (this.team()?.members || []).filter(m => m.role === role);
  }
}