import { Component, OnInit, OnDestroy } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { AuthService } from './shared/services/auth.service';
import { WebSocketService } from './shared/services/websocket.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule, RouterOutlet, RouterLink, RouterLinkActive,
    MatToolbarModule, MatButtonModule, MatIconModule, MatSidenavModule, MatListModule
  ],
  template: `
    <div class="app-container">
      @if (authService.isAuthenticated()) {
        <mat-toolbar class="toolbar">
          <mat-icon class="logo-icon">security</mat-icon>
          <span class="app-name">GhostWatch</span>
          <span class="spacer"></span>
          <nav class="nav-links">
            <a routerLink="/dashboard" routerLinkActive="active">
              <mat-icon>dashboard</mat-icon> Dashboard
            </a>
            <a routerLink="/incidents" routerLinkActive="active">
              <mat-icon>warning</mat-icon> Incidents
            </a>
            @if (authService.user()?.role === 'ADMIN') {
              <a routerLink="/admin" routerLinkActive="active">
                <mat-icon>admin_panel_settings</mat-icon> Admin
              </a>
            }
          </nav>
          <span class="spacer"></span>
          <span class="role-badge">{{ authService.user()?.role }}</span>
          <span class="user-name">{{ authService.user()?.fullName }}</span>
          <button mat-icon-button (click)="authService.logout()">
            <mat-icon>logout</mat-icon>
          </button>
        </mat-toolbar>
      }
      <main class="content">
        <router-outlet />
      </main>
    </div>
  `,
  styles: [`
    .app-container { min-height: 100vh; display: flex; flex-direction: column; }
    .toolbar {
      background: var(--bg-secondary);
      border-bottom: 1px solid rgba(100, 255, 218, 0.1);
      color: var(--text-primary);
    }
    .logo-icon { color: var(--accent); margin-right: 8px; }
    .app-name { font-weight: 700; font-size: 1.2rem; color: var(--accent); }
    .spacer { flex: 1; }
    .nav-links { display: flex; gap: 8px; }
    .nav-links a {
      display: flex; align-items: center; gap: 4px;
      padding: 6px 16px; border-radius: 8px;
      color: var(--text-secondary); font-size: 0.9rem; transition: all 0.2s;
    }
    .nav-links a:hover, .nav-links a.active { color: var(--accent); background: rgba(100, 255, 218, 0.08); }
    .nav-links mat-icon { font-size: 18px; width: 18px; height: 18px; }
    .role-badge {
      font-size: 0.7rem; padding: 2px 8px; border-radius: 8px; margin-right: 8px;
      background: rgba(100, 255, 218, 0.1); color: var(--accent); font-weight: 600;
    }
    .user-name { color: var(--text-secondary); margin-right: 8px; font-size: 0.85rem; }
    .content { flex: 1; padding: 24px; max-width: 1400px; margin: 0 auto; width: 100%; }
  `]
})
export class AppComponent implements OnInit, OnDestroy {
  constructor(
    public authService: AuthService,
    private wsService: WebSocketService
  ) {}

  ngOnInit() {
    if (this.authService.isAuthenticated()) {
      this.wsService.connect();
    }
  }

  ngOnDestroy() {
    this.wsService.disconnect();
  }
}
