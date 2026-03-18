import { Routes } from '@angular/router';

export const INCIDENT_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () => import('./components/kanban-board.component').then(m => m.KanbanBoardComponent)
  },
  {
    path: 'create',
    loadComponent: () => import('./components/incident-form.component').then(m => m.IncidentFormComponent)
  },
  {
    path: ':id',
    loadComponent: () => import('./components/incident-detail.component').then(m => m.IncidentDetailComponent)
  }
];
