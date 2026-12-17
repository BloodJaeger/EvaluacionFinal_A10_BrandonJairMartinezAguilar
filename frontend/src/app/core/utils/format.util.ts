/** Convierte una fecha ISO corta (YYYY-MM-DD) a formato local DD/MM/YYYY. */
export function formatDate(isoDate: string | null | undefined): string {
  if (!isoDate) {
    return '—';
  }
  const parts = isoDate.split('-');
  if (parts.length !== 3) {
    return isoDate;
  }
  const [year, month, day] = parts;
  return `${day}/${month}/${year}`;
}

/** Muestra un monto con dos decimales (o un guion si aún no existe). */
export function formatAmount(value: number | null | undefined): string {
  if (value === null || value === undefined) {
    return '—';
  }
  return Number(value).toFixed(2);
}

/** Convierte un Date local a YYYY-MM-DD sin desfase de zona horaria. */
export function toIsoDate(date: Date): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

/** Fecha de hoy en formato ISO corto (valor por defecto de los formularios). */
export function todayIso(): string {
  return toIsoDate(new Date());
}

/** Suma días a una fecha ISO corta (YYYY-MM-DD). */
export function addDaysIso(isoDate: string, days: number): string {
  const [year, month, day] = isoDate.split('-').map(Number);
  return toIsoDate(new Date(year, month - 1, day + days));
}
