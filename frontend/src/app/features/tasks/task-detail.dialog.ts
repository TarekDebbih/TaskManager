import { Component, Inject, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDividerModule } from '@angular/material/divider';

import { Comment, Task } from '../../core/models/api.models';
import { TaskApiService } from '../../core/services/task.service';
import { AuthService } from '../../core/auth/auth.service';

export interface TaskDetailData {
  task: Task;
}

export interface TaskDetailResult {
  deleted?: boolean;
  edit?: boolean;
}

@Component({
  selector: 'app-task-detail-dialog',
  standalone: true,
  imports: [DatePipe, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatIconModule, MatChipsModule, MatFormFieldModule, MatInputModule, MatDividerModule],
  template: `
    <h2 mat-dialog-title>{{ data.task.title }}</h2>
    <mat-dialog-content style="min-width:420px;">
      <div style="display:flex; gap:8px; margin-bottom:12px; flex-wrap:wrap;">
        <mat-chip [class]="'priority-' + data.task.priority.toLowerCase()">{{ data.task.priority }}</mat-chip>
        <mat-chip>{{ data.task.status }}</mat-chip>
        @if (data.task.dueDate) {
          <mat-chip><mat-icon>event</mat-icon> {{ data.task.dueDate | date:'dd/MM/yyyy' }}</mat-chip>
        }
        @if (data.task.assignee) {
          <mat-chip><mat-icon>person</mat-icon> {{ data.task.assignee.fullName }}</mat-chip>
        }
      </div>
      <p style="color:#333; white-space:pre-wrap;">{{ data.task.description || '—' }}</p>

      <mat-divider style="margin:16px 0;"></mat-divider>
      <h3 style="margin:0 0 8px;">Commentaires</h3>

      @if (comments().length === 0) {
        <p style="color:#666;">Aucun commentaire pour l'instant.</p>
      } @else {
        <ul style="list-style:none; padding:0; margin:0 0 12px;">
          @for (c of comments(); track c.id) {
            <li style="padding:8px 0; border-bottom:1px solid #eee;">
              <div style="font-size:13px; color:#555;">
                <strong>{{ c.author.fullName }}</strong> — {{ c.createdAt | date:'dd/MM HH:mm' }}
                @if (canDelete(c)) {
                  <button mat-icon-button (click)="deleteComment(c)" aria-label="Supprimer">
                    <mat-icon style="font-size:16px;">close</mat-icon>
                  </button>
                }
              </div>
              <div style="white-space:pre-wrap;">{{ c.content }}</div>
            </li>
          }
        </ul>
      }

      <form [formGroup]="commentForm" (ngSubmit)="addComment()">
        <mat-form-field appearance="outline" class="full-width">
          <mat-label>Ajouter un commentaire</mat-label>
          <textarea matInput formControlName="content" rows="2"></textarea>
        </mat-form-field>
        <button mat-stroked-button color="primary" type="submit" [disabled]="commentForm.invalid">
          <mat-icon>send</mat-icon> Envoyer
        </button>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button color="warn" (click)="remove()"><mat-icon>delete</mat-icon> Supprimer</button>
      <button mat-button (click)="ref.close({ edit: true })"><mat-icon>edit</mat-icon> Modifier</button>
      <button mat-flat-button color="primary" (click)="ref.close()">Fermer</button>
    </mat-dialog-actions>
  `
})
export class TaskDetailDialog {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(TaskApiService);
  private readonly auth = inject(AuthService);
  readonly ref = inject(MatDialogRef<TaskDetailDialog, TaskDetailResult>);

  readonly comments = signal<Comment[]>([]);

  readonly commentForm = this.fb.group({
    content: ['', [Validators.required, Validators.minLength(1)]]
  });

  constructor(@Inject(MAT_DIALOG_DATA) public readonly data: TaskDetailData) {
    this.api.listComments(data.task.id).subscribe(list => this.comments.set(list));
  }

  canDelete(c: Comment): boolean {
    return this.auth.user()?.id === c.author.id;
  }

  addComment() {
    if (this.commentForm.invalid) return;
    const content = this.commentForm.getRawValue().content!;
    this.api.addComment(this.data.task.id, content).subscribe(c => {
      this.comments.update(list => [...list, c]);
      this.commentForm.reset({ content: '' });
    });
  }

  deleteComment(c: Comment) {
    this.api.deleteComment(c.id).subscribe(() => {
      this.comments.update(list => list.filter(x => x.id !== c.id));
    });
  }

  remove() {
    if (!confirm('Supprimer cette tâche ?')) return;
    this.api.delete(this.data.task.id).subscribe(() => this.ref.close({ deleted: true }));
  }
}
