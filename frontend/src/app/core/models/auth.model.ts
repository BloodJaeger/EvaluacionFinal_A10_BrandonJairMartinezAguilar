/** Empleado tal como lo expone la API (nunca incluye la contraseña). */
export interface Employee {
  id: number;
  employeeNumber: string;
  fullName: string;
  birthDate: string;
  phone: string;
}

/** Credenciales de inicio de sesión (el número de empleado es el usuario). */
export interface LoginRequest {
  employeeNumber: string;
  password: string;
}

/** Respuesta de POST /api/auth/login. */
export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresInSeconds: number;
  employee: Employee;
}
