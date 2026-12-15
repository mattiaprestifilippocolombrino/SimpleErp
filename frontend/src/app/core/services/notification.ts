import { Injectable, signal } from '@angular/core';

export interface Notification {
  id: number;
  message: string;
  type: 'success' | 'error';
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  notifications = signal<Notification[]>([]);

  private nextId = 0;

  success(message: string): void {
    this.add(message, 'success');
  }

  error(message: string): void {
    this.add(message, 'error');
  }

  remove(id: number): void {
    this.notifications.update(items =>
      items.filter(item => item.id !== id)
    );
  }

  private add(message: string, type: Notification['type']): void {
    const id = ++this.nextId;

    this.notifications.update(items => [
      ...items,
      { id, message, type }
    ]);

    // Rimuove automaticamente la notifica dopo 4 secondi
    setTimeout(() => this.remove(id), 4000);
  }
}