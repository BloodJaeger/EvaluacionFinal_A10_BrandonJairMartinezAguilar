import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../api.config';
import { Rental, RentalReportFilters } from '../models/rental.model';
import { Vehicle } from '../models/vehicle.model';

/** Consultas de solo lectura de /api/reports. */
@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/reports`;

  /** Reporte de rentas realizadas, con filtros opcionales por estado y rango de fechas. */
  rentals(filters: RentalReportFilters = {}): Observable<Rental[]> {
    let params = new HttpParams();
    if (filters.status) {
      params = params.set('status', filters.status);
    }
    if (filters.from) {
      params = params.set('from', filters.from);
    }
    if (filters.to) {
      params = params.set('to', filters.to);
    }
    return this.http.get<Rental[]>(`${this.baseUrl}/rentals`, { params });
  }

  /** Rentas activas (vehículos actualmente rentados). */
  activeRentals(): Observable<Rental[]> {
    return this.http.get<Rental[]>(`${this.baseUrl}/active-rentals`);
  }

  /** Vehículos disponibles para rentar. */
  availableVehicles(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(`${this.baseUrl}/available-vehicles`);
  }
}
