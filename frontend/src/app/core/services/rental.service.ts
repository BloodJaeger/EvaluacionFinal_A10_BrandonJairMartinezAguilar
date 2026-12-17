import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../api.config';
import { Rental, RentalRequest, RentalStatus, ReturnRequest } from '../models/rental.model';

/** Registro de rentas y devoluciones (/api/rentals). */
@Injectable({ providedIn: 'root' })
export class RentalService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/rentals`;

  /** Lista rentas; el filtro por estado es opcional. */
  findAll(status?: RentalStatus | ''): Observable<Rental[]> {
    const params = status ? new HttpParams().set('status', status) : undefined;
    return this.http.get<Rental[]>(this.baseUrl, { params });
  }

  findById(id: number): Observable<Rental> {
    return this.http.get<Rental>(`${this.baseUrl}/${id}`);
  }

  /** Registra una renta (el vehículo debe estar DISPONIBLE). */
  create(request: RentalRequest): Observable<Rental> {
    return this.http.post<Rental>(this.baseUrl, request);
  }

  /** Registra la devolución: cierra la renta y actualiza el vehículo. */
  returnVehicle(id: number, request: ReturnRequest): Observable<Rental> {
    return this.http.post<Rental>(`${this.baseUrl}/${id}/return`, request);
  }
}
