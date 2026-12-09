import { Injectable, inject, signal } from '@angular/core';
import { Client } from '@stomp/stompjs';
import { AuthService } from './auth.service';
import { PriceEntry } from './models';

const WS_URL = 'ws://localhost:8080/ws';

@Injectable({ providedIn: 'root' })
export class LivePriceService {
  private auth = inject(AuthService);
  private client?: Client;

  latest = signal<PriceEntry | null>(null);
  connected = signal(false);

  connect() {
    if (this.client?.active || !this.auth.token) return;

    this.client = new Client({
      brokerURL: WS_URL,
      connectHeaders: { Authorization: `Bearer ${this.auth.token}` },
      reconnectDelay: 5000,
      onConnect: () => {
        this.connected.set(true);
        this.client!.subscribe('/topic/prices', (msg) => {
          this.latest.set(JSON.parse(msg.body) as PriceEntry);
        });
      },
      onWebSocketClose: () => this.connected.set(false),
      onStompError: (f) => console.error('STOMP error', f.headers['message']),
    });
    this.client.activate();
  }

  disconnect() {
    this.client?.deactivate();
    this.connected.set(false);
    this.latest.set(null);
  }
}