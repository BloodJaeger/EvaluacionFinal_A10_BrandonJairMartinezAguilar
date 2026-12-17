import { HttpErrorResponse } from '@angular/common/http';

import { ApiError } from '../models/api-error.model';

/**
 * Traduce cualquier error HTTP del backend al mensaje que ve el usuario.
 * El backend siempre responde con el formato ApiErrorResponse.
 */
export function extractErrorMessage(error: unknown): string {
  if (!(error instanceof HttpErrorResponse)) {
    return 'Ocurrió un error inesperado. Intenta nuevamente.';
  }
  if (error.status === 0) {
    return 'No se pudo conectar con el servidor. Verifica que el backend esté en ejecución.';
  }
  const body = error.error as Partial<ApiError> | string | null;
  if (body && typeof body === 'object') {
    const fieldErrors = body.fieldErrors;
    if (fieldErrors) {
      const messages = Object.values(fieldErrors).filter((message) => !!message);
      if (messages.length > 0) {
        return messages.join(' ');
      }
    }
    if (body.message) {
      return body.message;
    }
  }
  return `Error inesperado del servidor (HTTP ${error.status}).`;
}
