import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { TokenStorageService } from '../services/token-storage.service';

/**
 * Protege las rutas privadas: si no hay token en almacenamiento,
 * redirige al login.
 */
export const authGuard: CanActivateFn = () => {
  const tokenStorage = inject(TokenStorageService);
  const router = inject(Router);
  if (tokenStorage.getToken()) {
    return true;
  }
  return router.createUrlTree(['/login']);
};
