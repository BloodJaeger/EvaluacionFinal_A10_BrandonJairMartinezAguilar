import { Injectable, signal } from '@angular/core';

export type NotificationType = 'success' | 'error' | 'info';

export interface AppNotification {
  type: NotificationType;
  text: string;
}

/**
 * Notificaciones breves (toast) que se muestran en la parte superior de la pantalla.
 * Se usa un signal para que el componente Shell se actualice automáticamente.
 */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly notificationSignal = signal<AppNotification | null>(null);
  private timer: ReturnType<typeof setTimeout> | null = null;

  /** Notificación visible actualmente (o null). */
  readonly current = this.notificationSignal.asReadonly();

  success(text: string): void {
    this.show('success', text);
  }

  error(text: string): void {
    this.show('error', text);
  }

  info(text: string): void {
    this.show('info', text);
  }

  clear(): void {
    if (this.timer) {
      clearTimeout(this.timer);
      this.timer = null;
    }
    this.notificationSignal.set(null);
  }

  private show(type: NotificationType, text: string): void {
    this.clear();
    this.notificationSignal.set({ type, text });
    this.timer = setTimeout(() => this.notificationSignal.set(null), 5000);
  }
}
