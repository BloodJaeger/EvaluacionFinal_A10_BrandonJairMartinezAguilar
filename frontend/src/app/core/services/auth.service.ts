import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

import { API_BASE_URL } from '../api.config';
import { Employee, LoginRequest, LoginResponse } from '../models/auth.model';
import { TokenStorageService } from './token-storage.service';

/**
 * Sesión del empleado: inicio de sesión (POST /api/auth/login) y cierre de sesión.
 * El estado se expone con signals para que la interfaz reaccione sola.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly tokenStorage = inject(TokenStorageService);

  private readonly employeeSignal = signal<Employee | null>(this.tokenStorage.getEmployee());

  /** Empleado autenticado (null si no hay sesión). */
  readonly currentEmployee = this.employeeSignal.asReadonly();

  /** Indica si hay una sesión activa. */
  readonly isAuthenticated = computed(() => this.employeeSignal() !== null);

  /** Inicia sesión y guarda el token + los datos del empleado. */
  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${API_BASE_URL}/auth/login`, credentials).pipe(
      tap((response) => {
        this.tokenStorage.save(response.token, response.employee);
        this.employeeSignal.set(response.employee);
      }),
    );
  }

  /** Cierra la sesión y vuelve al login. */
  logout(): void {
    this.tokenStorage.clear();
    this.employeeSignal.set(null);
    void this.router.navigateByUrl('/login');
  }
}
