export type IncidentStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';
export type Priority = 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';
export type Severity = 'SEV1' | 'SEV2' | 'SEV3' | 'SEV4';

export interface UserSummary {
  id: number;
  fullName: string;
  email: string;
  avatarUrl?: string;
}

export interface Incident {
  id: number;
  title: string;
  description: string;
  status: IncidentStatus;
  priority: Priority;
  severity: Severity;
  assignedTo?: UserSummary;
  createdBy: UserSummary;
  resolvedAt?: string;
  slaDeadline?: string;
  tags: string[];
  createdAt: string;
  updatedAt: string;
}

export interface IncidentRequest {
  title: string;
  description?: string;
  priority?: Priority;
  severity?: Severity;
  assignedToId?: number;
  tags?: string[];
}

export interface StatusUpdateRequest {
  status: IncidentStatus;
  comment?: string;
}

export interface DashboardStats {
  totalIncidents: number;
  byStatus: Record<string, number>;
  byPriority: Record<string, number>;
  slaBreaches: number;
  avgResolutionHours: number;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
