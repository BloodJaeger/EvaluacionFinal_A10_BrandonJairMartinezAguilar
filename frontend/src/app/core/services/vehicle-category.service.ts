import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../api.config';
import { VehicleCategory } from '../models/vehicle.model';

/** Catálogo de categorías de vehículo (/api/vehicle-categories). */
@Injectable({ providedIn: 'root' })
export class VehicleCategoryService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/vehicle-categories`;

  findAll(): Observable<VehicleCategory[]> {
    return this.http.get<VehicleCategory[]>(this.baseUrl);
  }
}
