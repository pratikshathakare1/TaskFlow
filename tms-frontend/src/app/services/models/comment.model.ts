export interface CommentResponse {
  id: number;
  content: string;
  authorId: number;
  authorEmail: string;   // Make sure this exists to match backend
  authorName: string;    // ✅ NEW
  createdAt: string;     // ISO string
  updatedAt: string;     // ISO string
  editable: boolean;
}


export interface CommentCreateRequest {
  content: string;
}

export interface CommentUpdateRequest {
  content: string;
}