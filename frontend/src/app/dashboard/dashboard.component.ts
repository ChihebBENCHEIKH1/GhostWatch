import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';
import { IncidentService } from '../shared/services/incident.service';
import { DashboardStats } from '../shared/models/incident.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule, MatButtonModule, BaseChartDirective],
  template: `
    <div class="dashboard">
      <div class="dashboard-header">
        <h1>Dashboard</h1>
        <a routerLink="/incidents/create" mat-flat-button class="create-btn">
          <mat-icon>add</mat-icon> New Incident
        </a>
      </div>

      @if (stats) {
        <div class="stats-grid">
          <div class="stat-card">
            <mat-icon class="stat-icon total">confirmation_number</mat-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.totalIncidents }}</span>
              <span class="stat-label">Total Incidents</span>
            </div>
          </div>
          <div class="stat-card">
            <mat-icon class="stat-icon open">fiber_new</mat-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.byStatus['OPEN'] || 0 }}</span>
              <span class="stat-label">Open</span>
            </div>
          </div>
          <div class="stat-card">
            <mat-icon class="stat-icon breach">warning</mat-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.slaBreaches }}</span>
              <span class="stat-label">SLA Breaches</span>
            </div>
          </div>
          <div class="stat-card">
            <mat-icon class="stat-icon time">timer</mat-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.avgResolutionHours | number:'1.1-1' }}h</span>
              <span class="stat-label">Avg Resolution</span>
            </div>
          </div>
        </div>

        <div class="charts-grid">
          <div class="chart-card">
            <h3>Incidents by Status</h3>
            <canvas baseChart
              [data]="statusChartData"
              [options]="doughnutOptions"
              type="doughnut">
            </canvas>
          </div>
          <div class="chart-card">
            <h3>Incidents by Priority</h3>
            <canvas baseChart
              [data]="priorityChartData"
              [options]="barOptions"
              type="bar">
            </canvas>
          </div>
        </div>
      }
    </div>
  `,
  styles: [`
    .dashboard-header {
      display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;
    }
    .dashboard-header h1 { font-size: 1.5rem; font-weight: 700; }
    .create-btn {
      background: var(--accent) !important; color: var(--bg-primary) !important;
      font-weight: 600; border-radius: 8px;
    }
    .stats-grid {
      display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 32px;
    }
    .stat-card {
      background: var(--bg-secondary); border-radius: 12px; padding: 24px;
      display: flex; align-items: center; gap: 16px;
      border: 1px solid rgba(255, 255, 255, 0.06);
    }
    .stat-icon { font-size: 32px; width: 32px; height: 32px; }
    .stat-icon.total { color: var(--accent); }
    .stat-icon.open { color: var(--info); }
    .stat-icon.breach { color: var(--danger); }
    .stat-icon.time { color: var(--warning); }
    .stat-info { display: flex; flex-direction: column; }
    .stat-value { font-size: 1.8rem; font-weight: 700; }
    .stat-label { color: var(--text-secondary); font-size: 0.85rem; }
    .charts-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 24px; }
    .chart-card {
      background: var(--bg-secondary); border-radius: 12px; padding: 24px;
      border: 1px solid rgba(255, 255, 255, 0.06);
    }
    .chart-card h3 { margin-bottom: 16px; font-weight: 600; }
  `]
})
export class DashboardComponent implements OnInit {
  stats?: DashboardStats;

  statusChartData: ChartConfiguration<'doughnut'>['data'] = { labels: [], datasets: [] };
  priorityChartData: ChartConfiguration<'bar'>['data'] = { labels: [], datasets: [] };

  doughnutOptions: ChartConfiguration<'doughnut'>['options'] = {
    responsive: true,
    plugins: {
      legend: { position: 'bottom', labels: { color: '#e0e0e0' } }
    }
  };

  barOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    plugins: {
      legend: { display: false }
    },
    scales: {
      x: { ticks: { color: '#8892b0' }, grid: { color: 'rgba(255,255,255,0.05)' } },
      y: { ticks: { color: '#8892b0' }, grid: { color: 'rgba(255,255,255,0.05)' } }
    }
  };

  constructor(private incidentService: IncidentService) {}

  ngOnInit() {
    this.incidentService.getStats().subscribe(stats => {
      this.stats = stats;
      this.buildCharts(stats);
    });
  }

  private buildCharts(stats: DashboardStats) {
    const statusColors = ['#4d96ff', '#ffd93d', '#6bcb77', '#8892b0'];
    this.statusChartData = {
      labels: Object.keys(stats.byStatus),
      datasets: [{
        data: Object.values(stats.byStatus),
        backgroundColor: statusColors,
        borderWidth: 0
      }]
    };

    const priorityColors = ['#ff6b6b', '#ffd93d', '#4d96ff', '#6bcb77'];
    this.priorityChartData = {
      labels: Object.keys(stats.byPriority),
      datasets: [{
        data: Object.values(stats.byPriority),
        backgroundColor: priorityColors,
        borderRadius: 6
      }]
    };
  }
}
