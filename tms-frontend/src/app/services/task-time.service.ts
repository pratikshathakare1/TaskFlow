import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class TaskTimeService {

    private baseUrl = '/api';

    constructor(private http: HttpClient) { }

    /* ================= TIMER ================= */

    startTimer(taskId: number): Observable<void> {
        return this.http.post<void>(
            `${this.baseUrl}/tasks/${taskId}/timer/start`,
            {}
        );
    }

    stopTimer(taskId: number): Observable<void> {
        return this.http.post<void>(
            `${this.baseUrl}/tasks/${taskId}/timer/stop`,
            {}
        );
    }

    getActiveTimer(taskId: number) {
        return this.http.get<{
            startTime: string;
            elapsedSeconds: number;
        }>(`${this.baseUrl}/tasks/${taskId}/timer/active`);
    }


    /* ================= LOGS ================= */

    getLogs(taskId: number): Observable<any[]> {
        return this.http.get<any[]>(
            `${this.baseUrl}/tasks/${taskId}/time-logs`
        );
    }

    manual(
        taskId: number,
        payload: {
            durationMinutes: number;
            logDate: string;
            note?: string | undefined;
        }
    ): Observable<void> {
        return this.http.post<void>(
            `${this.baseUrl}/tasks/${taskId}/time-logs`,
            payload
        );
    }

    getTotalMinutes(taskId: number): Observable<{ totalMinutes: number }> {
        return this.http.get<{ totalMinutes: number }>(
            `${this.baseUrl}/tasks/${taskId}/time-logs/total`
        );
    }
}
