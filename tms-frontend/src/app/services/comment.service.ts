import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  CommentCreateRequest,
  CommentResponse,
  CommentUpdateRequest,
} from './models/comment.model';

@Injectable({ providedIn: 'root' })
export class CommentService {
  private http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/tasks';

  list(taskId: number): Observable<CommentResponse[]> {
    return this.http.get<CommentResponse[]>(`${this.baseUrl}/${taskId}/comments`);
    // JWT is attached by your existing interceptor
  }

  create(taskId: number, req: CommentCreateRequest): Observable<CommentResponse> {
    return this.http.post<CommentResponse>(`${this.baseUrl}/${taskId}/comments`, req);
  }

  update(taskId: number, commentId: number, req: CommentUpdateRequest): Observable<CommentResponse> {
    return this.http.put<CommentResponse>(`${this.baseUrl}/${taskId}/comments/${commentId}`, req);
  }

  delete(taskId: number, commentId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${taskId}/comments/${commentId}`);
  }
}