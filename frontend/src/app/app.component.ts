import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';

import { AuthService } from './core/auth/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, MatToolbarModule, MatButtonModule, MatIconModule, MatMenuModule],
  template: `
    <mat-toolbar color="primary">
      <a routerLink="/" style="color:inherit; text-decoration:none; display:flex; align-items:center; gap:8px;">
        <mat-icon>task_alt</mat-icon>
        <span>Task Manager</span>
      </a>
      <span class="spacer"></span>
      @if (isAuth()) {
        <a mat-button routerLink="/dashboard">Dashboard</a>
        <a mat-button routerLink="/teams">Équipes</a>
        <button mat-icon-button [matMenuTriggerFor]="userMenu"><mat-icon>account_circle</mat-icon></button>
        <mat-menu #userMenu="matMenu">
          <div style="padding:8px 16px;">
            <div style="font-weight:500;">{{ user()?.fullName }}</div>
            <div style="font-size:12px; color:#666;">{{ user()?.email }}</div>
          </div>
          <button mat-menu-item (click)="logout()">
            <mat-icon>logout</mat-icon>
            <span>Se déconnecter</span>
          </button>
        </mat-menu>
      } @else {
        <a mat-button routerLink="/login">Connexion</a>
        <a mat-button routerLink="/register">S'inscrire</a>
      }
    </mat-toolbar>
    <router-outlet></router-outlet>
  `
})
export class AppComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly user = computed(() => this.auth.user());
  readonly isAuth = computed(() => this.auth.isAuthenticated());

  logout() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
