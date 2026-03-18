import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipInputEvent, MatChipsModule } from '@angular/material/chips';
import { COMMA, ENTER } from '@angular/cdk/keycodes';
import { IncidentService } from '../../shared/services/incident.service';

@Component({
  selector: 'app-incident-form',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterLink,
    MatFormFieldModule, MatInputModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatChipsModule
  ],
  template: `
    <div class="form-container">
      <div class="form-header">
        <a routerLink="/incidents" class="back-link">
          <mat-icon>arrow_back</mat-icon> Back to Board
        </a>
        <h1>Create Incident</h1>
      </div>

      <form [formGroup]="form" (ngSubmit)="onSubmit()" class="incident-form">
        <mat-form-field appearance="outline">
          <mat-label>Title</mat-label>
          <input matInput formControlName="title" placeholder="Describe the incident">
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Description</mat-label>
          <textarea matInput formControlName="description" rows="4"
                    placeholder="Provide details about the incident"></textarea>
        </mat-form-field>

        <div class="form-row">
          <mat-form-field appearance="outline">
            <mat-label>Priority</mat-label>
            <mat-select formControlName="priority">
              <mat-option value="CRITICAL">Critical</mat-option>
              <mat-option value="HIGH">High</mat-option>
              <mat-option value="MEDIUM">Medium</mat-option>
              <mat-option value="LOW">Low</mat-option>
            </mat-select>
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Severity</mat-label>
            <mat-select formControlName="severity">
              <mat-option value="SEV1">SEV1 — Critical</mat-option>
              <mat-option value="SEV2">SEV2 — Major</mat-option>
              <mat-option value="SEV3">SEV3 — Minor</mat-option>
              <mat-option value="SEV4">SEV4 — Low</mat-option>
            </mat-select>
          </mat-form-field>
        </div>

        <mat-form-field appearance="outline">
          <mat-label>Tags</mat-label>
          <mat-chip-grid #chipGrid>
            @for (tag of tags; track tag) {
              <mat-chip-row (removed)="removeTag(tag)">
                {{ tag }}
                <button matChipRemove><mat-icon>cancel</mat-icon></button>
              </mat-chip-row>
            }
          </mat-chip-grid>
          <input matInput placeholder="Add tag..."
                 [matChipInputFor]="chipGrid"
                 [matChipInputSeparatorKeyCodes]="separatorKeyCodes"
                 (matChipInputTokenEnd)="addTag($event)">
        </mat-form-field>

        <div class="form-actions">
          <a mat-button routerLink="/incidents">Cancel</a>
          <button mat-flat-button class="submit-btn" type="submit" [disabled]="form.invalid">
            <mat-icon>add</mat-icon> Create Incident
          </button>
        </div>
      </form>
    </div>
  `,
  styles: [`
    .form-container { max-width: 700px; margin: 0 auto; }
    .form-header { margin-bottom: 24px; }
    .back-link {
      display: flex; align-items: center; gap: 4px;
      color: var(--text-secondary); font-size: 0.85rem; margin-bottom: 12px;
    }
    .form-header h1 { font-size: 1.5rem; font-weight: 700; }
    .incident-form {
      display: flex; flex-direction: column; gap: 4px;
      background: var(--bg-secondary); padding: 32px; border-radius: 16px;
      border: 1px solid rgba(100, 255, 218, 0.1);
    }
    mat-form-field { width: 100%; }
    .form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
    .form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 16px; }
    .submit-btn {
      background: var(--accent) !important; color: var(--bg-primary) !important;
      font-weight: 600; border-radius: 8px;
    }
  `]
})
export class IncidentFormComponent {
  form = this.fb.group({
    title: ['', Validators.required],
    description: [''],
    priority: ['MEDIUM'],
    severity: ['SEV3']
  });

  tags: string[] = [];
  separatorKeyCodes = [ENTER, COMMA];

  constructor(
    private fb: FormBuilder,
    private incidentService: IncidentService,
    private router: Router
  ) {}

  addTag(event: MatChipInputEvent) {
    const value = (event.value || '').trim();
    if (value) this.tags.push(value);
    event.chipInput.clear();
  }

  removeTag(tag: string) {
    this.tags = this.tags.filter(t => t !== tag);
  }

  onSubmit() {
    if (this.form.invalid) return;

    const request = { ...this.form.getRawValue(), tags: this.tags } as any;
    this.incidentService.create(request).subscribe({
      next: () => this.router.navigate(['/incidents']),
      error: (err) => console.error('Failed to create incident', err)
    });
  }
}
