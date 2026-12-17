import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';

import { routes } from './app.routes';
import { errorInterceptor } from './core/interceptors/error.interceptor';
import { jwtInterceptor } from './core/interceptors/jwt.interceptor';

/**
 * Configuración de la aplicación (Angular 22, zoneless: no se carga zone.js).
 * - provideRouter: rutas con componentes cargados de forma perezosa.
 * - provideHttpClient: interceptor que agrega el token JWT y otro que
 *   cierra la sesión cuando el backend responde 401.
 */
export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(withInterceptors([jwtInterceptor, errorInterceptor])),
  ],
};
