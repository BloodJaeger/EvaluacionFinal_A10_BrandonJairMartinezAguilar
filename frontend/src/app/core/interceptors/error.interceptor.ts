import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { TokenStorageService } from '../services/token-storage.service';

/**
 * Si el backend responde 401 (token vencido o inválido), se limpia la sesión
 * y se redirige al login. El error se propaga para que cada pantalla muestre
 * su propio mensaje.
 */
export const errorInterceptor: HttpInterceptorFn = (request, next) => {
  const tokenStorage = inject(TokenStorageService);
  const router = inject(Router);
  return next(request).pipe(
    catchError((error: unknown) => {
      const isLoginRequest = request.url.endsWith('/auth/login');
      if (error instanceof HttpErrorResponse && error.status === 401 && !isLoginRequest) {
        tokenStorage.clear();
        void router.navigateByUrl('/login');
      }
      return throwError(() => error);
    }),
  );
};
