import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Assignee } from './models/assignee.model';

@Injectable({ providedIn: 'root' })
export class TaskAssignmentService {
  private http = inject(HttpClient);
  private readonly base = '/api/tasks';

  list(taskId: number): Observable<Assignee[]> {
    return this.http.get<Assignee[]>(`${this.base}/${taskId}/assignees`);
  }

  add(taskId: number, userIds: number[]): Observable<Assignee[]> {
    return this.http.post<Assignee[]>(`${this.base}/${taskId}/assignees`, { userIds });
  }

  remove(taskId: number, userId: number): Observable<Assignee[]> {
    return this.http.delete<Assignee[]>(`${this.base}/${taskId}/assignees/${userId}`);
  }
}