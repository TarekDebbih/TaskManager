import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

import { TeamService } from '../../core/services/team.service';
import { Team } from '../../core/models/api.models';

@Component({
  selector: 'app-teams',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule, MatSnackBarModule],
  template: `
    <div class="page">
      <h1 style="margin-top:0;">Mes équipes</h1>

      <mat-card style="margin-bottom:24px;">
        <mat-card-header><mat-card-title>Créer une équipe</mat-card-title></mat-card-header>
        <mat-card-content>
          <form [formGroup]="form" (ngSubmit)="create()" style="display:flex; gap:16px; flex-wrap:wrap; align-items:flex-start;">
            <mat-form-field appearance="outline" style="flex:1; min-width:220px;">
              <mat-label>Nom</mat-label>
              <input matInput formControlName="name" />
            </mat-form-field>
            <mat-form-field appearance="outline" style="flex:2; min-width:260px;">
              <mat-label>Description</mat-label>
              <input matInput formControlName="description" />
            </mat-form-field>
            <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid" style="height:56px;">Créer</button>
          </form>
        </mat-card-content>
      </mat-card>

      @if (teams().length === 0) {
        <p>Aucune équipe pour l'instant.</p>
      } @else {
        <div class="card-grid">
          @for (t of teams(); track t.id) {
            <mat-card>
              <mat-card-header>
                <mat-card-title>{{ t.name }}</mat-card-title>
                <mat-card-subtitle>Propriétaire : {{ t.owner.fullName }}</mat-card-subtitle>
              </mat-card-header>
              <mat-card-content>
                <p style="color:#666; min-height:36px;">{{ t.description || '—' }}</p>
                <div style="font-size:13px;">Membres ({{ t.members.length }}):</div>
                <ul style="margin:4px 0 0; padding-left:20px;">
                  @for (m of t.members; track m.user.id) {
                    <li>{{ m.user.fullName }} <span style="color:#888;">— {{ m.role }}</span></li>
                  }
                </ul>
              </mat-card-content>
              <mat-card-actions>
                <a mat-button [routerLink]="['/teams', t.id]"><mat-icon>view_kanban</mat-icon> Tableau</a>
              </mat-card-actions>
            </mat-card>
          }
        </div>
      }
    </div>
  `
})
export class TeamsComponent {
  private readonly fb = inject(FormBuilder);
  private readonly teamSvc = inject(TeamService);
  private readonly snack = inject(MatSnackBar);

  readonly teams = signal<Team[]>([]);

  readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    description: ['']
  });

  constructor() {
    this.refresh();
  }

  refresh() {
    this.teamSvc.list().subscribe(t => this.teams.set(t));
  }

  create() {
    if (this.form.invalid) return;
    const { name, description } = this.form.getRawValue();
    this.teamSvc.create(name!, description ?? undefined).subscribe({
      next: () => {
        this.snack.open('Équipe créée', 'OK', { duration: 2500 });
        this.form.reset({ name: '', description: '' });
        this.refresh();
      },
      error: err => this.snack.open(err?.error?.message ?? 'Erreur', 'OK', { duration: 3000 })
    });
  }
}
