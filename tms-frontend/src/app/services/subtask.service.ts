import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Subtask } from '../models/subtask.model';

@Injectable({
  providedIn: 'root'
})
export class SubtaskService {

  private baseUrl = '/api';

  constructor(private http: HttpClient) {}

  /* ===================== Mapper ===================== */

  private mapSubtask(api: any): Subtask {
    return {
      id: api.id,
      title: api.title,
      isComplete: api.complete, // ✅ CRITICAL FIX
      completedAt: api.completedAt ?? null
    };
  }

  /* ===================== Fetch ===================== */

  getSubtasks(taskId: number): Observable<Subtask[]> {
    return this.http
      .get<any[]>(`${this.baseUrl}/tasks/${taskId}/subtasks`)
      .pipe(
        map(list => list.map(s => this.mapSubtask(s)))
      );
  }

  /* ===================== Create ===================== */

  createSubtask(taskId: number, title: string): Observable<Subtask> {
    return this.http
      .post<any>(`${this.baseUrl}/tasks/${taskId}/subtasks`, { title })
      .pipe(
        map(s => this.mapSubtask(s))
      );
  }

  /* ===================== Toggle ===================== */

  toggleSubtask(subtaskId: number): Observable<Subtask> {
    return this.http
      .patch<any>(`${this.baseUrl}/subtasks/${subtaskId}/toggle`, {})
      .pipe(
        map(s => this.mapSubtask(s))
      );
  }

  /* ===================== Delete ===================== */

  deleteSubtask(subtaskId: number): Observable<void> {
    return this.http.delete<void>(
      `${this.baseUrl}/subtasks/${subtaskId}`
    );
  }

  /* ===================== Summary ===================== */

  getSummary(taskId: number): Observable<{ total: number; completed: number }> {
    return this.http.get<{ total: number; completed: number }>(
      `${this.baseUrl}/tasks/${taskId}/subtasks/summary`
    );
  }
}
