// src/app/services/alerts.service.ts
import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface DueAlert {
  id: number;
  title: string;
  status: 'TODO'|'IN_PROGRESS'|'DONE';
  priority: 'HIGH'|'MEDIUM'|'LOW'|string;
  dueDate: string;           // ISO LocalDate (yyyy-MM-dd)
  bucket: 'OVERDUE'|'TODAY'|'SOON' | 'DONE';
}

@Injectable({ providedIn: 'root' })
export class AlertsService {
  private http = inject(HttpClient);
  getDueAlerts(soonDays = 3): Observable<DueAlert[]> {
    return this.http.get<DueAlert[]>(`/api/tasks/alerts?soonDays=${soonDays}`);
  }
}