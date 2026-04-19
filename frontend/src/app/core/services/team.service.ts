import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Team, User } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class TeamService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  list(): Observable<Team[]> {
    return this.http.get<Team[]>(`${this.base}/teams`);
  }

  get(id: string): Observable<Team> {
    return this.http.get<Team>(`${this.base}/teams/${id}`);
  }

  create(name: string, description?: string): Observable<Team> {
    return this.http.post<Team>(`${this.base}/teams`, { name, description });
  }

  addMember(teamId: string, userId: string): Observable<Team> {
    return this.http.post<Team>(`${this.base}/teams/${teamId}/members`, { userId });
  }

  removeMember(teamId: string, userId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/teams/${teamId}/members/${userId}`);
  }

  deleteTeam(teamId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/teams/${teamId}`);
  }

  listUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.base}/users`);
  }
}
