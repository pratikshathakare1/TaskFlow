import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';

export type TeamRole = 'MANAGER' | 'LEAD' | 'MEMBER';

export interface UserLite {
  id: number;
  fullName: string;
  email: string;
  role: 'ADMIN' | 'MANAGER' | 'MEMBER' | 'VIEWER';
}

export interface TeamMemberView {
  userId: number;
  fullName: string;
  email: string;
  role: TeamRole | string;
}

export interface TeamResponse {
  id: number;
  name: string;
  description: string | null;
  members: TeamMemberView[];
}

@Injectable({ providedIn: 'root' })
export class TeamsService {

  private http = inject(HttpClient);

  /* =========================================================
     User search (Admin utilities)
     ========================================================= */

  searchUsers(q: string) {
    const params = new HttpParams().set('q', q);
    return this.http.get<UserLite[]>('/api/admin/users/search', { params });
  }

  getAllUsersMinimal() {
    return this.http.get<UserLite[]>('/api/admin/users/minimal');
  }

  /* =========================================================
     Team CRUD (ADMIN / MANAGER via backend RBAC)
     ========================================================= */

  createTeam(payload: {
    name: string;
    description?: string | null;
    managerId?: number | null;
    leadId?: number | null;
    memberIds?: number[];
  }) {
    const headers = new HttpHeaders({
      'Cache-Control': 'no-cache, no-store, must-revalidate',
      'Pragma': 'no-cache',
      'Expires': '0'
    });

    return this.http.post<TeamResponse>(
      '/api/admin/teams',
      payload,
      { headers }
    );
  }

  /**
   * ✅ Primary team listing (used by Admin pages AND Team Settings tab)
   *
   * Backend behavior:
   * - ADMIN   → all teams
   * - MANAGER → only managed teams
   * - MEMBER  → 403
   */
  listTeams() {
    const params = new HttpParams().set('_t', String(Date.now())); // cache buster
    return this.http.get<TeamResponse[]>('/api/admin/teams', { params });
  }

  /**
   * ✅ Alias for Settings feature
   * Keeps naming intuitive in non-admin contexts.
   */
  getTeams() {
    return this.listTeams();
  }

  getTeam(teamId: number) {
    return this.http.get<TeamResponse>(`/api/admin/teams/${teamId}`);
  }

  updateTeam(
    teamId: number,
    payload: {
      name?: string;
      description?: string | null;
      managerId?: number | null;
      leadId?: number | null;
    }
  ) {
    const body: any = {};

    if (payload.name !== undefined) body.name = payload.name;
    if (payload.description !== undefined) body.description = payload.description;
    if (payload.managerId !== undefined) body.managerId = payload.managerId;
    if (payload.leadId !== undefined) body.leadId = payload.leadId;

    return this.http.patch<void>(`/api/admin/teams/${teamId}`, body);
  }

  deleteTeam(teamId: number) {
    return this.http.delete<void>(`/api/admin/teams/${teamId}`);
  }

  /* =========================================================
     Team members
     ========================================================= */

  upsertMember(teamId: number, userId: number, role: TeamRole) {
    return this.http.post<void>(
      `/api/admin/teams/${teamId}/members`,
      { userId, role }
    );
  }

  removeMember(teamId: number, userId: number) {
    return this.http.delete<void>(
      `/api/admin/teams/${teamId}/members/${userId}`
    );
  }
}