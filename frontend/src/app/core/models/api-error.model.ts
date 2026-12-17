/**
 * Formato único de error que devuelve la API (ApiErrorResponse del backend).
 */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  /** Solo presente en errores de validación (HTTP 400): campo -> mensaje. */
  fieldErrors?: Record<string, string> | null;
}
