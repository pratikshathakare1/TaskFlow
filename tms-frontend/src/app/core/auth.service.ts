import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';

export interface AuthResponse {
  token: string;
  userId: number;
  fullName: string;
  email: string;
  role: 'ADMIN' | 'MANAGER' | 'MEMBER' | 'VIEWER';
}

export interface AuthUser {
  id: number;
  fullName: string;
  email: string;
  role: 'ADMIN' | 'MANAGER' | 'MEMBER' | 'VIEWER';
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  /** Use relative base so Angular proxy forwards /api -> backend */
  private readonly baseUrl = '/api/auth';

  /** LocalStorage keys */
  private readonly TOKEN_KEY = 'taskflow_token';
  private readonly USER_KEY = 'taskflow_user';

  // -------- Public API --------

  login(email: string, password: string) {
    return this.http.post<AuthResponse>(`${this.baseUrl}/login`, { email, password }).pipe(
      tap(res => {
        localStorage.setItem(this.TOKEN_KEY, res.token);
        localStorage.setItem(this.USER_KEY, JSON.stringify({
          id: res.userId, fullName: res.fullName, email: res.email, role: res.role
        }));

        // Defer the navigate to avoid guard/route races that may override it
        Promise.resolve().then(() => {
          if (res.role === 'ADMIN') {
            this.router.navigate(['/admin']);
          } else {
            this.router.navigate(['/dashboard']);
          }
        });
      })
    );
  }


  register(fullName: string, email: string, password: string, confirmPassword: string) {
    return this.http.post(`${this.baseUrl}/register`, { fullName, email, password, confirmPassword });
  }


  logout(): void {
    // ✅ CALL BACKEND FIRST
    this.http.post<void>(`${this.baseUrl}/logout`, {}).subscribe({
      next: () => this.finalizeLogout(),
      error: () => this.finalizeLogout() // fail‑safe
    });
  }

  private finalizeLogout(): void {
    this.clearSession();
    this.router.navigate(['/login']);
  }


  /** Token getter kept for backward compatibility with your code */
  get token(): string | null { return this.getToken(); }
  get isAuthenticated(): boolean { return !!this.getToken(); }

  /** Current user from storage */
  getCurrentUser(): AuthUser | null {
    const raw = localStorage.getItem(this.USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as AuthUser;
    } catch {
      return null;
    }
  }

  /** Convenience: current user's id */
  getCurrentUserId(): number | null {
    return this.getCurrentUser()?.id ?? null;
  }

  // -------- Session helpers --------

  private setToken(token: string) {
    localStorage.setItem(this.TOKEN_KEY, token);
  }
  private getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  private setUser(user: AuthUser) {
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
  }
  private clearSession() {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
  }
  getCurrentRole(): 'ADMIN' | 'MANAGER' | 'MEMBER' | 'VIEWER' | null {
    return this.getCurrentUser()?.role ?? null;
  }

  isAdmin(): boolean {
    return this.getCurrentRole() === 'ADMIN';
  }
}