/** Cliente expuesto por la API. */
export interface Client {
  id: number;
  fullName: string;
  address: string;
  birthDate: string;
  phone: string;
}

/** Datos para crear o actualizar un cliente (POST/PUT /api/clients). */
export interface ClientRequest {
  fullName: string;
  address: string;
  birthDate: string;
  phone: string;
}
