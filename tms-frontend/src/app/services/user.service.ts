import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { UserLookup } from './models/user-lookup.model';

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);
  private readonly base = '/api/users';

  search(q: string): Observable<UserLookup[]> {
    const params = new HttpParams().set('q', q);
    return this.http.get<UserLookup[]>(`${this.base}/search`, { params });
  }

  // ✅ NEW: exact lookup by email
  getByEmail(email: string): Observable<UserLookup> {
    const params = new HttpParams().set('email', email);
    return this.http.get<UserLookup>(`${this.base}/by-email`, { params });
  }
}