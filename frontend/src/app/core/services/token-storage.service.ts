import { Injectable } from '@angular/core';

import { Employee } from '../models/auth.model';

const TOKEN_KEY = 'renta.token';
const EMPLOYEE_KEY = 'renta.employee';

/**
 * Guarda el token JWT y los datos del empleado en localStorage.
 * Está separado de AuthService para que el interceptor JWT pueda leer el
 * token sin crear una dependencia circular (AuthService -> HttpClient -> interceptor).
 */
@Injectable({ providedIn: 'root' })
export class TokenStorageService {
  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  getEmployee(): Employee | null {
    const stored = localStorage.getItem(EMPLOYEE_KEY);
    if (!stored) {
      return null;
    }
    try {
      return JSON.parse(stored) as Employee;
    } catch {
      return null;
    }
  }

  save(token: string, employee: Employee): void {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(EMPLOYEE_KEY, JSON.stringify(employee));
  }

  clear(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(EMPLOYEE_KEY);
  }
}
