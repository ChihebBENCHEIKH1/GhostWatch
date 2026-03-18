import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { MatTableModule } from '@angular/material/table';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { environment } from '@env/environment';

interface UserDto {
  id: number;
  fullName: string;
  email: string;
  role: string;
}

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatSelectModule, MatIconModule, MatSnackBarModule],
  template: `
    <div class="admin-container">
      <h1><mat-icon>admin_panel_settings</mat-icon> User Management</h1>
      <p class="subtitle">Manage roles and permissions for your team</p>

      <div class="table-card">
        <table mat-table [dataSource]="users" class="user-table">
          <ng-container matColumnDef="fullName">
            <th mat-header-cell *matHeaderCellDef>Name</th>
            <td mat-cell *matCellDef="let user">{{ user.fullName }}</td>
          </ng-container>

          <ng-container matColumnDef="email">
            <th mat-header-cell *matHeaderCellDef>Email</th>
            <td mat-cell *matCellDef="let user">{{ user.email }}</td>
          </ng-container>

          <ng-container matColumnDef="role">
            <th mat-header-cell *matHeaderCellDef>Role</th>
            <td mat-cell *matCellDef="let user">
              <mat-select [value]="user.role" (selectionChange)="updateRole(user.id, $event.value)">
                <mat-option value="ADMIN">Admin</mat-option>
                <mat-option value="MANAGER">Manager</mat-option>
                <mat-option value="ENGINEER">Engineer</mat-option>
              </mat-select>
            </td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns;"></tr>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .admin-container { max-width: 900px; margin: 0 auto; }
    h1 { display: flex; align-items: center; gap: 8px; font-size: 1.5rem; font-weight: 700; }
    .subtitle { color: var(--text-secondary); margin-bottom: 24px; }
    .table-card {
      background: var(--bg-secondary); border-radius: 12px; overflow: hidden;
      border: 1px solid rgba(100, 255, 218, 0.1);
    }
    .user-table { width: 100%; }
    th { color: var(--text-secondary) !important; font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.5px; }
    td { border-bottom-color: rgba(255, 255, 255, 0.04) !important; }
    mat-select { width: 140px; }
  `]
})
export class AdminComponent implements OnInit {
  users: UserDto[] = [];
  displayedColumns = ['fullName', 'email', 'role'];

  constructor(private http: HttpClient, private snackBar: MatSnackBar) {}

  ngOnInit() {
    this.loadUsers();
  }

  loadUsers() {
    this.http.get<UserDto[]>(`${environment.apiUrl}/users`).subscribe(users => this.users = users);
  }

  updateRole(userId: number, newRole: string) {
    this.http.patch<UserDto>(`${environment.apiUrl}/users/${userId}/role`, { role: newRole })
      .subscribe({
        next: () => this.snackBar.open('Role updated', 'OK', { duration: 3000 }),
        error: () => this.snackBar.open('Failed to update role', 'OK', { duration: 3000 })
      });
  }
}
