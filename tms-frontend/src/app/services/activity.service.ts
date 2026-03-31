import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type ActivityAction =
  | 'TASK_CREATED'
  | 'TASK_STATUS_CHANGED'
  | 'TASK_ASSIGNED'
  | 'TASK_PRIORITY_CHANGED'
  | 'COMMENT_ADDED'
  | 'TASK_DELETED';

export interface ActivityLogItem {
  id: number;
  taskId: number | null;
  actionCode: ActivityAction;
  message: string;
  createdAt: string; // ISO
}

@Injectable({ providedIn: 'root' })
export class ActivityService {
  private http = inject(HttpClient);
  getActivityFeed(): Observable<ActivityLogItem[]> {
    return this.http.get<ActivityLogItem[]>('/api/activity');
  }
}