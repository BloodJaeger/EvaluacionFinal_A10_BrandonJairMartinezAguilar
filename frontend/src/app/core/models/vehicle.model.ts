/** Estados posibles de un vehículo. */
export type VehicleStatus = 'DISPONIBLE' | 'RENTADO' | 'MANTENIMIENTO';

/** Códigos de categoría del catálogo. */
export type CategoryCode = 'ECONOMICO' | 'SEDAN' | 'SUV';

/** Categoría de vehículo (tabla catálogo). */
export interface VehicleCategory {
  id: number;
  code: CategoryCode;
  name: string;
  description: string;
  baseDailyRate: number;
}

/** Vehículo expuesto por la API, con su categoría anidada. */
export interface Vehicle {
  id: number;
  plate: string;
  model: string;
  characteristics: string | null;
  dailyRate: number;
  status: VehicleStatus;
  category: VehicleCategory;
}

/** Datos para crear o actualizar un vehículo (el estado no se envía aquí). */
export interface VehicleRequest {
  plate: string;
  model: string;
  characteristics: string | null;
  dailyRate: number;
  categoryId: number;
}

/** Filtros opcionales de GET /api/vehicles. */
export interface VehicleFilters {
  status?: VehicleStatus | '';
  categoryId?: number | '';
}
