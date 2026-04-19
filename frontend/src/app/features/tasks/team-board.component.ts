import { Component, computed, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

import { Task, TaskStatus, Team } from '../../core/models/api.models';
import { TaskApiService } from '../../core/services/task.service';
import { TeamService } from '../../core/services/team.service';
import { TaskFormDialog } from './task-form.dialog';
import { TaskDetailDialog, TaskDetailResult } from './task-detail.dialog';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-team-board',
  standalone: true,
  imports: [DatePipe, ReactiveFormsModule, MatCardModule, MatButtonModule, MatIconModule, MatChipsModule, MatDialogModule, MatFormFieldModule, MatSelectModule, MatInputModule, MatSnackBarModule],
  template: `
    <div class="page">
      @if (team(); as t) {
        <header style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px; gap:16px; flex-wrap:wrap;">
          <div>
            <h1 style="margin:0 0 4px;">{{ t.name }}</h1>
            <p style="margin:0; color:#666;">{{ t.description || '—' }} · {{ t.members.length }} membre(s)</p>
          </div>
          <div style="display:flex; gap:8px;">
            <button mat-flat-button color="primary" (click)="openCreate()"><mat-icon>add</mat-icon> Nouvelle tâche</button>
          </div>
        </header>

        @if (isOwner()) {
          <mat-card style="margin-bottom:16px;">
            <mat-card-header><mat-card-title>Ajouter un membre</mat-card-title></mat-card-header>
            <mat-card-content>
              <form [formGroup]="memberForm" (ngSubmit)="addMember()" style="display:flex; gap:16px; align-items:flex-start;">
                <mat-form-field appearance="outline" style="flex:1; min-width:260px;">
                  <mat-label>Utilisateur</mat-label>
                  <mat-select formControlName="userId">
                    @for (u of candidateMembers(); track u.id) {
                      <mat-option [value]="u.id">{{ u.fullName }} — {{ u.email }}</mat-option>
                    }
                  </mat-select>
                </mat-form-field>
                <button mat-stroked-button color="primary" type="submit" [disabled]="memberForm.invalid" style="height:56px;">
                  <mat-icon>person_add</mat-icon> Ajouter
                </button>
              </form>
            </mat-card-content>
          </mat-card>
        }

        <div class="kanban">
          @for (col of columns; track col.status) {
            <div class="kanban-col">
              <h3>{{ col.label }} ({{ tasksByStatus(col.status).length }})</h3>
              @for (task of tasksByStatus(col.status); track task.id) {
                <mat-card class="task-card" (click)="openDetail(task)">
                  <mat-card-content>
                    <div class="title">{{ task.title }}</div>
                    <div class="meta">
                      <mat-chip [class]="'priority-' + task.priority.toLowerCase()">{{ task.priority }}</mat-chip>
                      @if (task.dueDate) { <span><mat-icon style="font-size:14px; vertical-align:middle;">event</mat-icon> {{ task.dueDate | date:'dd/MM' }}</span> }
                      @if (task.assignee) { <span><mat-icon style="font-size:14px; vertical-align:middle;">person</mat-icon> {{ task.assignee.fullName }}</span> }
                    </div>
                  </mat-card-content>
                </mat-card>
              }
              @if (tasksByStatus(col.status).length === 0) {
                <p style="color:#999; font-size:13px; text-align:center; padding:8px;">Aucune tâche</p>
              }
            </div>
          }
        </div>
      } @else {
        <p>Chargement…</p>
      }
    </div>
  `
})
export class TeamBoardComponent {
  private readonly teamSvc = inject(TeamService);
  private readonly taskApi = inject(TaskApiService);
  private readonly dialog = inject(MatDialog);
  private readonly fb = inject(FormBuilder);
  private readonly snack = inject(MatSnackBar);
  private readonly auth = inject(AuthService);

  readonly id = input.required<string>();

  readonly team = signal<Team | null>(null);
  readonly tasks = signal<Task[]>([]);
  readonly allUsers = signal<{ id: string; email: string; fullName: string }[]>([]);

  readonly isOwner = computed(() => {
    const t = this.team();
    const me = this.auth.user();
    return !!t && !!me && t.owner.id === me.id;
  });

  readonly candidateMembers = computed(() => {
    const t = this.team();
    if (!t) return [];
    const memberIds = new Set(t.members.map(m => m.user.id));
    return this.allUsers().filter(u => !memberIds.has(u.id));
  });

  readonly columns: { status: TaskStatus; label: string }[] = [
    { status: 'TODO', label: 'À faire' },
    { status: 'IN_PROGRESS', label: 'En cours' },
    { status: 'DONE', label: 'Terminées' }
  ];

  readonly memberForm = this.fb.group({
    userId: ['', Validators.required]
  });

  constructor() {
    queueMicrotask(() => this.refresh());
  }

  tasksByStatus(status: TaskStatus): Task[] {
    return this.tasks().filter(t => t.status === status);
  }

  refresh() {
    const teamId = this.id();
    this.teamSvc.get(teamId).subscribe(team => this.team.set(team));
    this.taskApi.listForTeam(teamId).subscribe(list => this.tasks.set(list));
    this.teamSvc.listUsers().subscribe(u => this.allUsers.set(u));
  }

  openCreate() {
    const team = this.team();
    if (!team) return;
    const ref = this.dialog.open(TaskFormDialog, { data: { team } });
    ref.afterClosed().subscribe(result => {
      if (result) this.refresh();
    });
  }

  openDetail(task: Task) {
    const ref = this.dialog.open(TaskDetailDialog, { data: { task } });
    ref.afterClosed().subscribe((result?: TaskDetailResult) => {
      if (result?.deleted) {
        this.refresh();
      } else if (result?.edit) {
        const team = this.team();
        if (!team) return;
        const editRef = this.dialog.open(TaskFormDialog, { data: { team, task } });
        editRef.afterClosed().subscribe(r => { if (r) this.refresh(); });
      }
    });
  }

  addMember() {
    if (this.memberForm.invalid) return;
    const team = this.team();
    if (!team) return;
    const userId = this.memberForm.getRawValue().userId!;
    this.teamSvc.addMember(team.id, userId).subscribe({
      next: () => {
        this.snack.open('Membre ajouté', 'OK', { duration: 2000 });
        this.memberForm.reset({ userId: '' });
        this.refresh();
      },
      error: err => this.snack.open(err?.error?.message ?? 'Erreur', 'OK', { duration: 3000 })
    });
  }
}
