import { Employee } from './auth.model';
import { Client } from './client.model';
import { Vehicle } from './vehicle.model';

/** Estados posibles de una renta. */
export type RentalStatus = 'ACTIVA' | 'FINALIZADA';

/** Renta expuesta por la API, con cliente, vehículo y empleado anidados. */
export interface Rental {
  id: number;
  client: Client;
  vehicle: Vehicle;
  employee: Employee;
  startDate: string;
  estimatedEndDate: string;
  actualEndDate: string | null;
  dailyRate: number;
  totalAmount: number | null;
  status: RentalStatus;
  reportedFault: boolean;
  returnNotes: string | null;
  createdAt: string;
}

/** Datos para registrar una renta (POST /api/rentals). */
export interface RentalRequest {
  clientId: number;
  vehicleId: number;
  startDate: string;
  estimatedEndDate: string;
}

/** Datos para registrar la devolución (POST /api/rentals/{id}/return). */
export interface ReturnRequest {
  actualEndDate: string;
  reportedFault: boolean;
  returnNotes: string | null;
}

/** Filtros opcionales del reporte de rentas. */
export interface RentalReportFilters {
  status?: RentalStatus | '';
  from?: string;
  to?: string;
}
