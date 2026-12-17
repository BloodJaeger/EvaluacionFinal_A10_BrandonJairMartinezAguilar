import { Routes } from '@angular/router';

import { authGuard } from './core/guards/auth.guard';

/**
 * Rutas de la aplicación:
 * - /login es pública.
 * - El resto vive dentro de Shell (barra lateral + barra superior) y está
 *   protegido por authGuard (requiere token JWT).
 */
export const routes: Routes = [
  {
    path: 'login',
    title: 'Iniciar sesión · Renta de Vehículos',
    loadComponent: () => import('./features/login/login').then((m) => m.Login),
  },
  {
    path: '',
    title: 'Renta de Vehículos',
    canActivate: [authGuard],
    loadComponent: () => import('./features/shell/shell').then((m) => m.Shell),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        title: 'Panel · Renta de Vehículos',
        loadComponent: () => import('./features/dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'clients',
        title: 'Clientes · Renta de Vehículos',
        loadComponent: () => import('./features/clients/clients').then((m) => m.Clients),
      },
      {
        path: 'vehicles',
        title: 'Vehículos · Renta de Vehículos',
        loadComponent: () => import('./features/vehicles/vehicles').then((m) => m.Vehicles),
      },
      {
        path: 'rentals',
        title: 'Rentas · Renta de Vehículos',
        loadComponent: () => import('./features/rentals/rentals').then((m) => m.Rentals),
      },
      {
        path: 'reports',
        title: 'Reportes · Renta de Vehículos',
        loadComponent: () => import('./features/reports/reports').then((m) => m.Reports),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
