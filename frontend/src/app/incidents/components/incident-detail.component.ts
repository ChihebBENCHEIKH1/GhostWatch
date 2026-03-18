import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatDividerModule } from '@angular/material/divider';
import { IncidentService } from '../../shared/services/incident.service';
import { Incident } from '../../shared/models/incident.model';

interface TimelineEvent {
  id: number;
  eventType: string;
  fieldName: string;
  oldValue: string;
  newValue: string;
  comment: string;
  userName: string;
  createdAt: string;
}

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

        <!-- Audit Timeline -->
        <div class="timeline-section">
          <h2><mat-icon>timeline</mat-icon> Activity Timeline</h2>
          <div class="timeline">
            @for (event of timeline; track event.id) {
              <div class="timeline-item">
                <div class="timeline-dot" [class]="getEventClass(event.eventType)"></div>
                <div class="timeline-content">
                  <div class="timeline-header">
                    <span class="timeline-user">{{ event.userName }}</span>
                    <span class="timeline-time">{{ event.createdAt | date:'short' }}</span>
                  </div>
                  <div class="timeline-body">
                    <mat-icon class="event-icon">{{ getEventIcon(event.eventType) }}</mat-icon>
                    <span>{{ formatEvent(event) }}</span>
                  </div>
                  @if (event.comment) {
                    <div class="timeline-comment">
                      <mat-icon>comment</mat-icon> {{ event.comment }}
                    </div>
                  }
                </div>
              </div>
            }
            @if (timeline.length === 0) {
              <div class="no-events">No activity recorded yet.</div>
            }
          </div>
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

    /* Timeline styles */
    .timeline-section {
      margin-top: 24px; background: var(--bg-secondary); padding: 32px;
      border-radius: 16px; border: 1px solid rgba(100, 255, 218, 0.1);
    }
    .timeline-section h2 {
      display: flex; align-items: center; gap: 8px;
      font-size: 1.1rem; font-weight: 600; margin-bottom: 24px;
    }
    .timeline { position: relative; padding-left: 24px; }
    .timeline::before {
      content: ''; position: absolute; left: 7px; top: 0; bottom: 0;
      width: 2px; background: rgba(255, 255, 255, 0.08);
    }
    .timeline-item { position: relative; margin-bottom: 24px; }
    .timeline-dot {
      position: absolute; left: -20px; top: 4px;
      width: 12px; height: 12px; border-radius: 50%;
      background: var(--text-secondary); border: 2px solid var(--bg-secondary);
    }
    .timeline-dot.created { background: var(--accent); }
    .timeline-dot.status-changed { background: var(--warning); }
    .timeline-dot.assigned { background: var(--info); }
    .timeline-dot.resolved { background: var(--success); }
    .timeline-dot.commented { background: var(--text-secondary); }
    .timeline-content {
      background: var(--bg-card); border-radius: 10px; padding: 14px;
      border: 1px solid rgba(255, 255, 255, 0.04);
    }
    .timeline-header { display: flex; justify-content: space-between; margin-bottom: 6px; }
    .timeline-user { font-weight: 600; font-size: 0.85rem; }
    .timeline-time { color: var(--text-secondary); font-size: 0.78rem; }
    .timeline-body {
      display: flex; align-items: center; gap: 6px;
      color: var(--text-secondary); font-size: 0.85rem;
    }
    .event-icon { font-size: 16px; width: 16px; height: 16px; }
    .timeline-comment {
      display: flex; align-items: flex-start; gap: 6px; margin-top: 8px;
      padding: 8px 12px; background: rgba(255, 255, 255, 0.03);
      border-radius: 6px; font-size: 0.85rem; color: var(--text-secondary);
    }
    .timeline-comment mat-icon { font-size: 14px; width: 14px; height: 14px; margin-top: 2px; }
    .no-events { color: var(--text-secondary); text-align: center; padding: 20px; }
  `]
})
export class IncidentDetailComponent implements OnInit {
  incident?: Incident;
  timeline: TimelineEvent[] = [];

  constructor(
    private route: ActivatedRoute,
    private incidentService: IncidentService
  ) {}

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.incidentService.getById(id).subscribe(incident => this.incident = incident);
    this.incidentService.getTimeline(id).subscribe(events => this.timeline = events);
  }

  isSlaBreached(): boolean {
    return !!this.incident?.slaDeadline && new Date(this.incident.slaDeadline) < new Date();
  }

  getEventIcon(type: string): string {
    const icons: Record<string, string> = {
      CREATED: 'add_circle', STATUS_CHANGED: 'swap_horiz',
      PRIORITY_CHANGED: 'priority_high', ASSIGNED: 'person_add',
      COMMENTED: 'comment', RESOLVED: 'check_circle', REOPENED: 'replay'
    };
    return icons[type] || 'info';
  }

  getEventClass(type: string): string {
    const classes: Record<string, string> = {
      CREATED: 'created', STATUS_CHANGED: 'status-changed',
      ASSIGNED: 'assigned', RESOLVED: 'resolved', COMMENTED: 'commented'
    };
    return classes[type] || '';
  }

  formatEvent(event: TimelineEvent): string {
    switch (event.eventType) {
      case 'CREATED': return 'created this incident';
      case 'STATUS_CHANGED': return `changed status from ${event.oldValue} to ${event.newValue}`;
      case 'PRIORITY_CHANGED': return `changed priority from ${event.oldValue} to ${event.newValue}`;
      case 'ASSIGNED': return `assigned to ${event.newValue}`;
      case 'RESOLVED': return 'resolved this incident';
      case 'REOPENED': return 'reopened this incident';
      default: return event.eventType.toLowerCase().replace('_', ' ');
    }
  }
}
