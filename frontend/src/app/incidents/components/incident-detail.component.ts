import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatDividerModule } from '@angular/material/divider';
import { IncidentService } from '../../shared/services/incident.service';
import { Incident } from '../../shared/models/incident.model';

@Component({
  selector: 'app-incident-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, MatButtonModule, MatIconModule, MatChipsModule, MatDividerModule],
  template: `
    @if (incident) {
      <div class="detail-container">
        <a routerLink="/incidents" class="back-link">
          <mat-icon>arrow_back</mat-icon> Back to Board
        </a>

        <div class="detail-card">
          <div class="detail-header">
            <div>
              <span class="badge priority-{{ incident.priority | lowercase }}">{{ incident.priority }}</span>
              <span class="badge" [class]="'status-' + incident.status.toLowerCase()">{{ incident.status }}</span>
              <span class="severity-tag">{{ incident.severity }}</span>
            </div>
            <span class="incident-id">#{{ incident.id }}</span>
          </div>

          <h1>{{ incident.title }}</h1>

          @if (incident.description) {
            <p class="description">{{ incident.description }}</p>
          }

          <mat-divider></mat-divider>

          <div class="meta-grid">
            <div class="meta-item">
              <span class="meta-label">Created By</span>
              <span class="meta-value">{{ incident.createdBy.fullName }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">Assigned To</span>
              <span class="meta-value">{{ incident.assignedTo?.fullName || 'Unassigned' }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">Created</span>
              <span class="meta-value">{{ incident.createdAt | date:'medium' }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">SLA Deadline</span>
              <span class="meta-value" [class.breached]="isSlaBreached()">
                {{ incident.slaDeadline ? (incident.slaDeadline | date:'medium') : 'N/A' }}
              </span>
            </div>
            @if (incident.resolvedAt) {
              <div class="meta-item">
                <span class="meta-label">Resolved At</span>
                <span class="meta-value">{{ incident.resolvedAt | date:'medium' }}</span>
              </div>
            }
          </div>

          @if (incident.tags?.length) {
            <div class="tags-section">
              <span class="meta-label">Tags</span>
              <div class="tags">
                @for (tag of incident.tags; track tag) {
                  <mat-chip>{{ tag }}</mat-chip>
                }
              </div>
            </div>
          }
        </div>
      </div>
    }
  `,
  styles: [`
    .detail-container { max-width: 800px; margin: 0 auto; }
    .back-link {
      display: flex; align-items: center; gap: 4px;
      color: var(--text-secondary); font-size: 0.85rem; margin-bottom: 16px;
    }
    .detail-card {
      background: var(--bg-secondary); padding: 32px; border-radius: 16px;
      border: 1px solid rgba(100, 255, 218, 0.1);
    }
    .detail-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
    .detail-header > div { display: flex; gap: 8px; align-items: center; }
    .incident-id { color: var(--text-secondary); font-size: 0.9rem; }
    .severity-tag { color: var(--text-secondary); font-size: 0.8rem; }
    h1 { font-size: 1.4rem; font-weight: 700; margin-bottom: 12px; }
    .description { color: var(--text-secondary); line-height: 1.6; margin-bottom: 20px; }
    mat-divider { margin: 20px 0; border-color: rgba(255, 255, 255, 0.06); }
    .meta-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-top: 20px; }
    .meta-item { display: flex; flex-direction: column; gap: 4px; }
    .meta-label { color: var(--text-secondary); font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.5px; }
    .meta-value { font-weight: 500; }
    .breached { color: var(--danger); }
    .tags-section { margin-top: 20px; }
    .tags { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 8px; }
  `]
})
export class IncidentDetailComponent implements OnInit {
  incident?: Incident;

  constructor(
    private route: ActivatedRoute,
    private incidentService: IncidentService
  ) {}

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.incidentService.getById(id).subscribe(incident => this.incident = incident);
  }

  isSlaBreached(): boolean {
    return !!this.incident?.slaDeadline && new Date(this.incident.slaDeadline) < new Date();
  }
}
