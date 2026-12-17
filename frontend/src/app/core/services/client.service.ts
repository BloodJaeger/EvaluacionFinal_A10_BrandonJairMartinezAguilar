import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../api.config';
import { Client, ClientRequest } from '../models/client.model';

/** Operaciones CRUD sobre /api/clients. */
@Injectable({ providedIn: 'root' })
export class ClientService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/clients`;

  /** Lista clientes; si se indica un nombre, el backend filtra por ese texto. */
  findAll(name?: string): Observable<Client[]> {
    const trimmed = name?.trim() ?? '';
    const params = trimmed ? new HttpParams().set('name', trimmed) : undefined;
    return this.http.get<Client[]>(this.baseUrl, { params });
  }

  findById(id: number): Observable<Client> {
    return this.http.get<Client>(`${this.baseUrl}/${id}`);
  }

  create(request: ClientRequest): Observable<Client> {
    return this.http.post<Client>(this.baseUrl, request);
  }

  update(id: number, request: ClientRequest): Observable<Client> {
    return this.http.put<Client>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
