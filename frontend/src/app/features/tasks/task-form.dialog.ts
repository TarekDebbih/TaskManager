import { Component, Inject, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';

import { Team, Task, TaskPriority, TaskStatus } from '../../core/models/api.models';
import { CreateTaskBody, TaskApiService, UpdateTaskBody } from '../../core/services/task.service';

export interface TaskFormData {
  team: Team;
  task?: Task;
}

@Component({
  selector: 'app-task-form-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatDatepickerModule],
  template: `
    <h2 mat-dialog-title>{{ data.task ? 'Modifier la tâche' : 'Nouvelle tâche' }}</h2>
    <form [formGroup]="form" (ngSubmit)="save()">
      <mat-dialog-content style="display:flex; flex-direction:column; gap:8px; min-width:360px;">
        <mat-form-field appearance="outline">
          <mat-label>Titre</mat-label>
          <input matInput formControlName="title" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Description</mat-label>
          <textarea matInput formControlName="description" rows="3"></textarea>
        </mat-form-field>
        <div style="display:flex; gap:8px;">
          <mat-form-field appearance="outline" style="flex:1;">
            <mat-label>Statut</mat-label>
            <mat-select formControlName="status">
              <mat-option value="TODO">À faire</mat-option>
              <mat-option value="IN_PROGRESS">En cours</mat-option>
              <mat-option value="DONE">Terminée</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline" style="flex:1;">
            <mat-label>Priorité</mat-label>
            <mat-select formControlName="priority">
              <mat-option value="LOW">Faible</mat-option>
              <mat-option value="MEDIUM">Moyenne</mat-option>
              <mat-option value="HIGH">Haute</mat-option>
            </mat-select>
          </mat-form-field>
        </div>
        <div style="display:flex; gap:8px;">
          <mat-form-field appearance="outline" style="flex:1;">
            <mat-label>Échéance</mat-label>
            <input matInput [matDatepicker]="picker" formControlName="dueDate" />
            <mat-datepicker-toggle matIconSuffix [for]="picker"></mat-datepicker-toggle>
            <mat-datepicker #picker></mat-datepicker>
          </mat-form-field>
          <mat-form-field appearance="outline" style="flex:1;">
            <mat-label>Assignée à</mat-label>
            <mat-select formControlName="assigneeId">
              <mat-option [value]="null">— Aucun —</mat-option>
              @for (m of data.team.members; track m.user.id) {
                <mat-option [value]="m.user.id">{{ m.user.fullName }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
        </div>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button mat-button type="button" (click)="ref.close()">Annuler</button>
        <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid">
          {{ data.task ? 'Enregistrer' : 'Créer' }}
        </button>
      </mat-dialog-actions>
    </form>
  `
})
export class TaskFormDialog {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(TaskApiService);
  readonly ref = inject(MatDialogRef<TaskFormDialog>);

  readonly form = this.fb.group({
    title: ['', [Validators.required, Validators.minLength(2)]],
    description: [''],
    status: ['TODO' as TaskStatus],
    priority: ['MEDIUM' as TaskPriority],
    dueDate: [null as Date | null],
    assigneeId: [null as string | null]
  });

  constructor(@Inject(MAT_DIALOG_DATA) public readonly data: TaskFormData) {
    if (data.task) {
      this.form.patchValue({
        title: data.task.title,
        description: data.task.description ?? '',
        status: data.task.status,
        priority: data.task.priority,
        dueDate: data.task.dueDate ? new Date(data.task.dueDate) : null,
        assigneeId: data.task.assignee?.id ?? null
      });
    }
  }

  save() {
    if (this.form.invalid) return;
    const v = this.form.getRawValue();
    const dueDateIso = v.dueDate ? this.toIsoDate(v.dueDate) : null;

    if (this.data.task) {
      const body: UpdateTaskBody = {
        title: v.title!,
        description: v.description ?? '',
        status: v.status!,
        priority: v.priority!,
        clearAssignee: v.assigneeId === null,
        assigneeId: v.assigneeId ?? undefined,
        clearDueDate: dueDateIso === null,
        dueDate: dueDateIso ?? undefined
      };
      this.api.update(this.data.task.id, body).subscribe(task => this.ref.close(task));
    } else {
      const body: CreateTaskBody = {
        teamId: this.data.team.id,
        title: v.title!,
        description: v.description ?? '',
        status: v.status!,
        priority: v.priority!,
        dueDate: dueDateIso,
        assigneeId: v.assigneeId
      };
      this.api.create(body).subscribe(task => this.ref.close(task));
    }
  }

  private toIsoDate(d: Date): string {
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
  }
}
