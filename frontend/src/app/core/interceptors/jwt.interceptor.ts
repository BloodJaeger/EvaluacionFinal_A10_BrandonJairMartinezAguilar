import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { TokenStorageService } from '../services/token-storage.service';

/**
 * Agrega el encabezado Authorization: Bearer <token> a todas las peticiones.
 * Si no hay sesión, la petición se envía tal cual (el backend responderá 401).
 */
export const jwtInterceptor: HttpInterceptorFn = (request, next) => {
  const token = inject(TokenStorageService).getToken();
  if (!token) {
    return next(request);
  }
  const authorizedRequest = request.clone({
    setHeaders: { Authorization: `Bearer ${token}` },
  });
  return next(authorizedRequest);
};
