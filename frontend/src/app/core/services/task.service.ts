import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Comment, Task, TaskPriority, TaskStatus } from '../models/api.models';

export interface CreateTaskBody {
  teamId: string;
  title: string;
  description?: string;
  status?: TaskStatus;
  priority?: TaskPriority;
  dueDate?: string | null;
  assigneeId?: string | null;
}

export interface UpdateTaskBody {
  title?: string;
  description?: string;
  status?: TaskStatus;
  priority?: TaskPriority;
  dueDate?: string | null;
  assigneeId?: string | null;
  clearAssignee?: boolean;
  clearDueDate?: boolean;
}

@Injectable({ providedIn: 'root' })
export class TaskApiService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  listForTeam(teamId: string): Observable<Task[]> {
    return this.http.get<Task[]>(`${this.base}/tasks`, { params: new HttpParams().set('teamId', teamId) });
  }

  listMine(): Observable<Task[]> {
    return this.http.get<Task[]>(`${this.base}/tasks`, { params: new HttpParams().set('mine', 'true') });
  }

  get(id: string): Observable<Task> {
    return this.http.get<Task>(`${this.base}/tasks/${id}`);
  }

  create(body: CreateTaskBody): Observable<Task> {
    return this.http.post<Task>(`${this.base}/tasks`, body);
  }

  update(id: string, body: UpdateTaskBody): Observable<Task> {
    return this.http.patch<Task>(`${this.base}/tasks/${id}`, body);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/tasks/${id}`);
  }

  listComments(taskId: string): Observable<Comment[]> {
    return this.http.get<Comment[]>(`${this.base}/tasks/${taskId}/comments`);
  }

  addComment(taskId: string, content: string): Observable<Comment> {
    return this.http.post<Comment>(`${this.base}/tasks/${taskId}/comments`, { content });
  }

  deleteComment(commentId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/comments/${commentId}`);
  }
}
