import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CdkDragDrop, DragDropModule } from '@angular/cdk/drag-drop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { Subject, Subscription, debounceTime, distinctUntilChanged } from 'rxjs';
import { IncidentService } from '../../shared/services/incident.service';
import { WebSocketService } from '../../shared/services/websocket.service';
import { Incident, IncidentStatus } from '../../shared/models/incident.model';

interface KanbanColumn {
  status: IncidentStatus;
  label: string;
  icon: string;
  color: string;
  incidents: Incident[];
}

@Component({
  selector: 'app-kanban-board',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterLink, DragDropModule,
    MatButtonModule, MatIconModule, MatChipsModule, MatSnackBarModule,
    MatFormFieldModule, MatInputModule
  ],
  template: `
    <div class="board-header">
      <h1>Incident Board</h1>
      <mat-form-field appearance="outline" class="search-field">
        <mat-icon matPrefix>search</mat-icon>
        <input matInput placeholder="Search incidents..." [(ngModel)]="searchQuery"
               (ngModelChange)="onSearch($event)">
        @if (searchQuery) {
          <button mat-icon-button matSuffix (click)="clearSearch()">
            <mat-icon>close</mat-icon>
          </button>
        }
      </mat-form-field>
      <a routerLink="/incidents/create" mat-flat-button class="create-btn">
        <mat-icon>add</mat-icon> New Incident
      </a>
    </div>

    <div class="kanban-board">
      @for (column of columns; track column.status) {
        <div class="kanban-column">
          <div class="column-header" [style.border-color]="column.color">
            <mat-icon [style.color]="column.color">{{ column.icon }}</mat-icon>
            <span class="column-title">{{ column.label }}</span>
            <span class="column-count">{{ column.incidents.length }}</span>
          </div>

          <div
            class="column-body"
            cdkDropList
            [cdkDropListData]="column.incidents"
            [id]="column.status"
            [cdkDropListConnectedTo]="columnIds"
            (cdkDropListDropped)="onDrop($event, column.status)">

            @for (incident of column.incidents; track incident.id) {
              <div class="incident-card" cdkDrag>
                <div class="card-header">
                  <span class="badge priority-{{ incident.priority | lowercase }}">
                    {{ incident.priority }}
                  </span>
                  <span class="severity">{{ incident.severity }}</span>
                </div>
                <a [routerLink]="['/incidents', incident.id]" class="card-title">
                  {{ incident.title }}
                </a>
                <div class="card-meta">
                  @if (incident.assignedTo) {
                    <span class="assignee">
                      <mat-icon>person</mat-icon> {{ incident.assignedTo.fullName }}
                    </span>
                  }
                  @if (incident.slaDeadline) {
                    <span class="sla" [class.breached]="isSlaBreached(incident)">
                      <mat-icon>schedule</mat-icon> {{ formatSla(incident.slaDeadline) }}
                    </span>
                  }
                </div>
                @if (incident.tags?.length) {
                  <div class="card-tags">
                    @for (tag of incident.tags; track tag) {
                      <mat-chip>{{ tag }}</mat-chip>
                    }
                  </div>
                }
              </div>
            }

            @if (column.incidents.length === 0) {
              <div class="empty-column">
                <mat-icon>inbox</mat-icon>
                <span>No incidents</span>
              </div>
            }
          </div>
        </div>
      }
    </div>
  `,
  styles: [`
    .board-header {
      display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;
    }
    .board-header h1 { font-size: 1.5rem; font-weight: 700; }
    .search-field { width: 300px; margin: 0 16px; }
    .create-btn {
      background: var(--accent) !important; color: var(--bg-primary) !important;
      font-weight: 600; border-radius: 8px;
    }
    .kanban-board {
      display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px;
      min-height: calc(100vh - 160px);
    }
    .kanban-column {
      background: var(--bg-secondary); border-radius: 12px;
      display: flex; flex-direction: column; overflow: hidden;
    }
    .column-header {
      display: flex; align-items: center; gap: 8px;
      padding: 16px; border-bottom: 2px solid;
      font-weight: 600;
    }
    .column-title { flex: 1; }
    .column-count {
      background: rgba(255, 255, 255, 0.1); padding: 2px 10px;
      border-radius: 12px; font-size: 0.8rem;
    }
    .column-body {
      flex: 1; padding: 12px; display: flex; flex-direction: column; gap: 12px;
      min-height: 200px;
    }
    .incident-card {
      background: var(--bg-card); border-radius: 10px; padding: 14px;
      border: 1px solid rgba(255, 255, 255, 0.06);
      cursor: grab; transition: transform 0.15s, box-shadow 0.15s;
    }
    .incident-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
    }
    .card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
    .severity { color: var(--text-secondary); font-size: 0.75rem; }
    .card-title { font-weight: 500; font-size: 0.9rem; display: block; margin-bottom: 10px; }
    .card-meta { display: flex; gap: 12px; font-size: 0.78rem; color: var(--text-secondary); }
    .card-meta mat-icon { font-size: 14px; width: 14px; height: 14px; vertical-align: middle; }
    .sla.breached { color: var(--danger); }
    .card-tags { display: flex; gap: 4px; flex-wrap: wrap; margin-top: 8px; }
    .empty-column {
      display: flex; flex-direction: column; align-items: center; justify-content: center;
      flex: 1; color: var(--text-secondary); gap: 8px; opacity: 0.5;
    }
    .cdk-drag-preview {
      box-shadow: 0 8px 32px rgba(0, 0, 0, 0.5);
      border-radius: 10px; background: var(--bg-card);
    }
    .cdk-drag-placeholder { opacity: 0.3; }
    .cdk-drag-animating { transition: transform 250ms cubic-bezier(0, 0, 0.2, 1); }
  `]
})
export class KanbanBoardComponent implements OnInit, OnDestroy {
  columns: KanbanColumn[] = [
    { status: 'OPEN', label: 'Open', icon: 'fiber_new', color: '#4d96ff', incidents: [] },
    { status: 'IN_PROGRESS', label: 'In Progress', icon: 'pending', color: '#ffd93d', incidents: [] },
    { status: 'RESOLVED', label: 'Resolved', icon: 'check_circle', color: '#6bcb77', incidents: [] },
    { status: 'CLOSED', label: 'Closed', icon: 'archive', color: '#8892b0', incidents: [] }
  ];

  columnIds = this.columns.map(c => c.status);
  searchQuery = '';
  private searchSubject = new Subject<string>();
  private wsSub?: Subscription;

  constructor(
    private incidentService: IncidentService,
    private wsService: WebSocketService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit() {
    this.loadIncidents();

    this.searchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged()
    ).subscribe(query => {
      if (query.trim()) {
        this.incidentService.search(query).subscribe(page => {
          for (const col of this.columns) {
            col.incidents = page.content.filter(i => i.status === col.status);
          }
        });
      } else {
        this.loadIncidents();
      }
    });

    this.wsSub = this.wsService.incidentUpdates.subscribe(event => {
      this.snackBar.open(
        `${event.triggeredBy} ${event.eventType.toLowerCase().replace('_', ' ')} incident "${event.title}"`,
        'OK', { duration: 4000, panelClass: 'dark-snackbar' }
      );
      this.loadIncidents();
    });
  }

  ngOnDestroy() {
    this.wsSub?.unsubscribe();
    this.searchSubject.complete();
  }

  onSearch(query: string) {
    this.searchSubject.next(query);
  }

  clearSearch() {
    this.searchQuery = '';
    this.loadIncidents();
  }

  loadIncidents() {
    this.incidentService.getAll({ size: 100 }).subscribe(page => {
      for (const col of this.columns) {
        col.incidents = page.content.filter(i => i.status === col.status);
      }
    });
  }

  onDrop(event: CdkDragDrop<Incident[]>, newStatus: IncidentStatus) {
    if (event.previousContainer === event.container) return;

    const incident = event.previousContainer.data[event.previousIndex];
    this.incidentService.updateStatus(incident.id, { status: newStatus }).subscribe({
      next: () => this.loadIncidents(),
      error: () => this.snackBar.open('Failed to update status', 'OK', { duration: 3000 })
    });
  }

  isSlaBreached(incident: Incident): boolean {
    return !!incident.slaDeadline && new Date(incident.slaDeadline) < new Date();
  }

  formatSla(deadline: string): string {
    const diff = new Date(deadline).getTime() - Date.now();
    if (diff < 0) return 'SLA Breached';
    const hours = Math.floor(diff / 3600000);
    if (hours < 24) return `${hours}h left`;
    return `${Math.floor(hours / 24)}d left`;
  }
}
