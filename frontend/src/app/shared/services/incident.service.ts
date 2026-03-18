import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';
import {
  Incident, IncidentRequest, StatusUpdateRequest,
  DashboardStats, Page, IncidentStatus, Priority
} from '../models/incident.model';

@Injectable({ providedIn: 'root' })
export class IncidentService {
  private readonly baseUrl = `${environment.apiUrl}/incidents`;

  constructor(private http: HttpClient) {}

  getAll(params?: {
    status?: IncidentStatus;
    priority?: Priority;
    assignedToId?: number;
    page?: number;
    size?: number;
  }): Observable<Page<Incident>> {
    let httpParams = new HttpParams();
    if (params?.status) httpParams = httpParams.set('status', params.status);
    if (params?.priority) httpParams = httpParams.set('priority', params.priority);
    if (params?.assignedToId) httpParams = httpParams.set('assignedToId', params.assignedToId.toString());
    if (params?.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
    if (params?.size) httpParams = httpParams.set('size', params.size.toString());

    return this.http.get<Page<Incident>>(this.baseUrl, { params: httpParams });
  }

  getById(id: number): Observable<Incident> {
    return this.http.get<Incident>(`${this.baseUrl}/${id}`);
  }

  create(request: IncidentRequest): Observable<Incident> {
    return this.http.post<Incident>(this.baseUrl, request);
  }

  update(id: number, request: IncidentRequest): Observable<Incident> {
    return this.http.put<Incident>(`${this.baseUrl}/${id}`, request);
  }

  updateStatus(id: number, request: StatusUpdateRequest): Observable<Incident> {
    return this.http.patch<Incident>(`${this.baseUrl}/${id}/status`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  search(query: string, page = 0, size = 20): Observable<Page<Incident>> {
    const params = new HttpParams()
      .set('q', query)
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<Page<Incident>>(`${this.baseUrl}/search`, { params });
  }

  getTimeline(id: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/${id}/timeline`);
  }

  getStats(): Observable<DashboardStats> {
    return this.http.get<DashboardStats>(`${this.baseUrl}/stats`);
  }
}
