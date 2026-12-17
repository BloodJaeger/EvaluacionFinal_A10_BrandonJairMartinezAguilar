import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';

/**
 * Diseño de la aplicación autenticada: barra lateral de navegación,
 * barra superior con el empleado conectado y las notificaciones (toast),
 * y el router-outlet donde se cargan las pantallas hijas.
 */
@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './shell.html',
  styleUrl: './shell.css',
})
export class Shell {
  protected readonly auth = inject(AuthService);
  protected readonly notifications = inject(NotificationService);

  protected logout(): void {
    this.auth.logout();
  }

  protected dismissNotification(): void {
    this.notifications.clear();
  }
}
