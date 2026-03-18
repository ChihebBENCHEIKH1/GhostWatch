import { Injectable } from '@angular/core';
import { Client, IMessage } from '@stomp/stompjs';
import { Subject } from 'rxjs';
import { environment } from '@env/environment';

export interface IncidentEvent {
  incidentId: number;
  title: string;
  eventType: string;
  oldValue: string;
  newValue: string;
  triggeredBy: string;
  assignedTo: string;
  timestamp: string;
}

@Injectable({ providedIn: 'root' })
export class WebSocketService {
  private client!: Client;
  private incidentUpdates$ = new Subject<IncidentEvent>();

  incidentUpdates = this.incidentUpdates$.asObservable();

  connect() {
    this.client = new Client({
      brokerURL: environment.wsUrl.replace('http', 'ws') + '/websocket',
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    this.client.onConnect = () => {
      this.client.subscribe('/topic/incidents', (message: IMessage) => {
        const event: IncidentEvent = JSON.parse(message.body);
        this.incidentUpdates$.next(event);
      });
    };

    this.client.activate();
  }

  disconnect() {
    if (this.client?.active) {
      this.client.deactivate();
    }
  }
}
