import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { TaskApiService } from '../../core/services/task.service';
import { TeamService } from '../../core/services/team.service';
import { Task, Team } from '../../core/models/api.models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [DatePipe, RouterLink, MatCardModule, MatButtonModule, MatChipsModule, MatIconModule, MatProgressSpinnerModule],
  template: `
    <div class="page">
      <h1 style="margin-top:0;">Tableau de bord</h1>

      @if (loading()) {
        <mat-spinner diameter="32"></mat-spinner>
      } @else {
        <section>
          <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:12px;">
            <h2 style="margin:0;">Mes équipes</h2>
            <a mat-stroked-button routerLink="/teams"><mat-icon>groups</mat-icon> Gérer</a>
          </div>
          @if (teams().length === 0) {
            <p>Aucune équipe. <a routerLink="/teams">Crée ta première équipe</a>.</p>
          } @else {
            <div class="card-grid">
              @for (t of teams(); track t.id) {
                <mat-card>
                  <mat-card-header><mat-card-title>{{ t.name }}</mat-card-title></mat-card-header>
                  <mat-card-content>
                    <p style="color:#666; min-height:36px;">{{ t.description || '—' }}</p>
                    <div style="font-size:12px; color:#666;">{{ t.members.length }} membre(s)</div>
                  </mat-card-content>
                  <mat-card-actions>
                    <a mat-button [routerLink]="['/teams', t.id]">Ouvrir le tableau</a>
                  </mat-card-actions>
                </mat-card>
              }
            </div>
          }
        </section>

        <section style="margin-top:32px;">
          <h2>Mes tâches assignées</h2>
          @if (myTasks().length === 0) {
            <p>Aucune tâche assignée pour l'instant.</p>
          } @else {
            <div class="card-grid">
              @for (task of myTasks(); track task.id) {
                <mat-card>
                  <mat-card-content>
                    <div class="title">{{ task.title }}</div>
                    <div class="meta">
                      <mat-chip [class]="'priority-' + task.priority.toLowerCase()">{{ task.priority }}</mat-chip>
                      <mat-chip>{{ task.status }}</mat-chip>
                      @if (task.dueDate) {
                        <span><mat-icon style="font-size:14px; vertical-align:middle;">event</mat-icon> {{ task.dueDate | date:'dd/MM/yyyy' }}</span>
                      }
                    </div>
                  </mat-card-content>
                  <mat-card-actions>
                    <a mat-button [routerLink]="['/teams', task.teamId]">Voir</a>
                  </mat-card-actions>
                </mat-card>
              }
            </div>
          }
        </section>
      }
    </div>
  `
})
export class DashboardComponent {
  private readonly taskApi = inject(TaskApiService);
  private readonly teamSvc = inject(TeamService);

  readonly teams = signal<Team[]>([]);
  readonly myTasks = signal<Task[]>([]);
  readonly loading = signal(true);

  constructor() {
    Promise.all([
      new Promise<Team[]>(r => this.teamSvc.list().subscribe({ next: r, error: () => r([]) })),
      new Promise<Task[]>(r => this.taskApi.listMine().subscribe({ next: r, error: () => r([]) }))
    ]).then(([teams, tasks]) => {
      this.teams.set(teams);
      this.myTasks.set(tasks);
      this.loading.set(false);
    });
  }
}
