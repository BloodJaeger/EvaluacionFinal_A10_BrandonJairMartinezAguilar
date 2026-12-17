/**
 * Ruta base de la API.
 * En desarrollo se usa "/api" y el proxy de Angular (proxy.conf.json) redirige
 * las peticiones hacia http://localhost:8080.
 * Si el frontend se sirve desde otro origen, cambiar por 'http://localhost:8080/api'
 * (el backend ya permite CORS desde localhost).
 */
export const API_BASE_URL = '/api';
