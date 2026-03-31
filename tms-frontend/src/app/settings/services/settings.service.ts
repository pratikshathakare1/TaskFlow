import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface UserProfile {
    id: number;
    fullName: string;
    email: string;
    role: 'ADMIN' | 'MANAGER' | 'MEMBER' | 'VIEWER';

    // profile
    avatarColour?: string;
    bio?: string;

    // ✅ notification preferences
    notifyAssigned?: boolean;
    notifyComment?: boolean;
    notifySubtask?: boolean;
    notifyOverdue?: boolean;
    notifyTeam?: boolean;
}


@Injectable({ providedIn: 'root' })
export class SettingsService {
    private http = inject(HttpClient);
    private readonly base = '/api/users/me';

    getProfile(): Observable<UserProfile> {
        return this.http.get<UserProfile>(this.base);
    }

    updateProfile(payload: {
        fullName?: string;
        email?: string;
        currentPassword?: string;
        avatarColour?: string;
        bio?: string;
    }): Observable<UserProfile> {
        return this.http.patch<UserProfile>(`${this.base}/profile`, payload);
    }

    deleteAccount(confirmEmail: string): Observable<void> {
        return this.http.delete<void>(this.base, {
            body: { confirmEmail }
        });
    }

    changePassword(payload: {
        currentPassword: string;
        newPassword: string;
    }): Observable<void> {
        return this.http.patch<void>(`${this.base}/password`, payload);
    }

    updateTheme(theme: 'LIGHT' | 'DARK' | 'SYSTEM') {
        return this.http.patch<void>(
            `${this.base}/preferences`,
            { theme }
        );
    }

    updateNotifications(payload: {
        notifyAssigned?: boolean;
        notifyComment?: boolean;
        notifySubtask?: boolean;
        notifyOverdue?: boolean;
        notifyTeam?: boolean;
    }) {
        return this.http.patch<void>(
            `${this.base}/preferences`,
            payload
        );
    }
}