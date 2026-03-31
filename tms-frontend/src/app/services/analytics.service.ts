import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TaskSummaryDTO {
  totalTasks: number;
  byStatus: { todo: number; inProgress: number; done: number; };
  byPriority: { high: number; medium: number; low: number; };
  completionRate: number;   // 1 decimal
  overdueCount: number;
  tasksThisWeek: number;
}

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private http = inject(HttpClient);

  getTaskSummary(): Observable<TaskSummaryDTO> {
    return this.http.get<TaskSummaryDTO>('/api/tasks/summary');
  }
}