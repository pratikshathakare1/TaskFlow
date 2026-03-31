import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';

export type Role = 'ADMIN' | 'MANAGER' | 'MEMBER' | 'VIEWER';

export interface AdminUser {
  id: number;
  fullName: string;
  email: string;
  role: Role;
  active: boolean;
  createdAt: string;
  // NEW
  teams?: string[];  // optional to keep backward compatibility
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private http = inject(HttpClient);

  getAllUsers(role?: '' | Role, status: 'active' | 'inactive' | 'all' = 'active') {
    let params = new HttpParams().set('_t', String(Date.now())); // cache-buster
    if (role !== undefined && role !== null) params = params.set('role', role); // '' allowed
    if (status) params = params.set('status', status);

    const headers = new HttpHeaders({
      'Cache-Control': 'no-cache, no-store, must-revalidate',
      Pragma: 'no-cache',
      Expires: '0',
    });

    return this.http.get<AdminUser[]>('/api/admin/users', { params, headers });
  }

  updateRole(id: number, role: Role) {
    return this.http.patch<void>(`/api/admin/users/${id}/role`, { role });
  }

  updateStatus(id: number, active: boolean) {
    return this.http.patch<void>(`/api/admin/users/${id}/status`, { active });
  }

  deleteUser(id: number) {
    return this.http.delete<void>(`/api/admin/users/${id}`);
  }

  updateUser(id: number, payload: { fullName: string; email: string }) {
    return this.http.patch<void>(`/api/admin/users/${id}`, payload);
  }

  getUserTasks(userId: number, scope: 'owner' | 'assigned' | 'all' = 'all') {
    return this.http.get<any[]>(`/api/admin/users/${userId}/tasks`, { params: { scope } });
  }

  createTaskForUser(userId: number, payload: any) {
    return this.http.post(`/api/admin/users/${userId}/tasks`, payload);
  }

  getAllUsersMinimal() {
  return this.http.get<
    { id: number; fullName: string; email: string }[]
  >('/api/admin/users/minimal');
}
}