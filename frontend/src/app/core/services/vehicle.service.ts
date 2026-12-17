import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../api.config';
import { Vehicle, VehicleFilters, VehicleRequest, VehicleStatus } from '../models/vehicle.model';

/** Operaciones sobre /api/vehicles (CRUD + cambio manual de estado). */
@Injectable({ providedIn: 'root' })
export class VehicleService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/vehicles`;

  /** Lista vehículos con filtros opcionales por estado y categoría. */
  findAll(filters: VehicleFilters = {}): Observable<Vehicle[]> {
    let params = new HttpParams();
    if (filters.status) {
      params = params.set('status', filters.status);
    }
    if (filters.categoryId) {
      params = params.set('categoryId', filters.categoryId);
    }
    return this.http.get<Vehicle[]>(this.baseUrl, { params });
  }

  findById(id: number): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${this.baseUrl}/${id}`);
  }

  create(request: VehicleRequest): Observable<Vehicle> {
    return this.http.post<Vehicle>(this.baseUrl, request);
  }

  update(id: number, request: VehicleRequest): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${this.baseUrl}/${id}`, request);
  }

  /**
   * Cambio manual de estado (PATCH /api/vehicles/{id}/status).
   * Solo permite DISPONIBLE <-> MANTENIMIENTO: el backend rechaza RENTADO (RN-08).
   */
  updateStatus(id: number, status: VehicleStatus): Observable<Vehicle> {
    return this.http.patch<Vehicle>(`${this.baseUrl}/${id}/status`, { status });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
