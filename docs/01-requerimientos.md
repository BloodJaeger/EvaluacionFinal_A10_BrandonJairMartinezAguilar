# 01. Análisis de Requerimientos

**Proyecto:** Sistema de Renta de Vehículos
**Alcance de la versión:** aplicación web local (backend + frontend + PostgreSQL en Docker), con un único rol `EMPLOYEE`.

---

## 1. Contexto del negocio

Una empresa renta vehículos de forma presencial. El empleado atiende al cliente, verifica la disponibilidad del vehículo, registra el periodo de renta y, al finalizar, registra la devolución. Mientras la renta está activa el vehículo no puede asignarse a otra operación; si al devolverlo se reporta una falla mecánica, el vehículo queda en mantenimiento y tampoco puede rentarse.

> Flujo general: Cliente → Selección de vehículo → Disponibilidad → Renta → Devolución → Liberación del vehículo

## 2. Actor único

| Actor | Descripción |
|---|---|
| `EMPLOYEE` | Empleado autenticado. Gestiona clientes y vehículos, registra rentas y devoluciones, consulta disponibilidad y reportes. Se identifica con su número de empleado y contraseña. |

No existen roles administrativos ni permisos granulares en esta versión.

## 3. Requerimientos funcionales

| Código | Requerimiento | Prioridad |
|---|---|---|
| RF-01 | Iniciar sesión con número de empleado y contraseña; el sistema devuelve un token JWT. | Alta |
| RF-02 | Proteger todos los endpoints (excepto el login) exigiendo el token JWT; responder 401 si falta o es inválido. | Alta |
| RF-03 | Consultar la información del empleado autenticado (`GET /api/auth/me`). | Media |
| RF-04 | Gestionar clientes: listar (con búsqueda por nombre), consultar, crear, actualizar y eliminar. | Alta |
| RF-05 | Gestionar vehículos: listar (con filtro por estado y categoría), consultar, crear, actualizar y eliminar. | Alta |
| RF-06 | Consultar el catálogo de categorías de vehículos. | Media |
| RF-07 | Cambiar manualmente el estado de un vehículo únicamente entre `DISPONIBLE` y `MANTENIMIENTO`. El estado `RENTADO` solo lo modifica el flujo de renta/devolución. | Alta |
| RF-08 | Consultar los vehículos disponibles para renta (estado `DISPONIBLE`). | Alta |
| RF-09 | Registrar una renta indicando cliente, vehículo y fechas; el sistema valida disponibilidad, congela la tarifa diaria, marca el vehículo como `RENTADO` y crea la renta en estado `ACTIVA`. | Alta |
| RF-10 | Registrar la devolución de una renta activa indicando fecha real, si hubo falla mecánica y observaciones; el sistema calcula el total, cierra la renta y libera o envía a mantenimiento el vehículo. | Alta |
| RF-11 | Consultar rentas activas y el histórico de rentas finalizadas. | Alta |
| RF-12 | Reportes básicos: rentas realizadas en un rango de fechas, rentas activas y vehículos disponibles (más un resumen para el dashboard). | Alta |
| RF-13 | En el frontend: cerrar sesión descartando el token y redirigir al login cuando la API responda 401. | Media |

## 4. Requerimientos no funcionales

| Código | Requerimiento |
|---|---|
| RNF-01 | API REST que intercambia JSON, sin estado en el servidor (stateless). |
| RNF-02 | Validación de todas las entradas con Bean Validation y respuestas de error uniformes (`ApiErrorResponse`). |
| RNF-03 | Contraseñas almacenadas con BCrypt; JWT firmado con HS256 y expiración configurable (por defecto 8 horas). |
| RNF-04 | Las operaciones de renta y devolución son transaccionales (se guardan renta y vehículo en la misma transacción). |
| RNF-05 | Separación por capas: Controller → Service → Repository, con DTOs y un manejador global de excepciones. |
| RNF-06 | Base de datos PostgreSQL 17 ejecutada en Docker Compose; el esquema se versiona en `database/schema.sql`. |
| RNF-07 | Pruebas unitarias con JUnit 5 + Mockito centradas en el servicio de rentas y devoluciones. |
| RNF-08 | Interfaz Angular 22 en español, con componentes standalone y navegación protegida por guard funcional. |

## 5. Reglas de negocio

| Código | Regla | Dónde se valida |
|---|---|---|
| RN-01 | Un vehículo solo puede rentarse si su estado es `DISPONIBLE` (nunca `RENTADO` ni `MANTENIMIENTO`). | `RentalService` (HTTP 409) + índice único parcial `ux_rental_active_vehicle` |
| RN-02 | Al registrar una renta, el vehículo pasa automáticamente a `RENTADO` y la renta queda `ACTIVA`. | `RentalService` (transaccional) |
| RN-03 | La fecha de inicio de una renta no puede ser anterior a hoy y la fecha de fin estimada debe ser posterior a la de inicio. | DTOs (`@FutureOrPresent`, validación cruzada) + `RentalService` + `ck_rental_estimated` |
| RN-04 | Una renta `ACTIVA` no tiene fecha real ni total; al devolver se registran ambas y pasa a `FINALIZADA`. | `RentalService` + `ck_rental_closure` |
| RN-05 | Devolución sin falla → vehículo `DISPONIBLE`; devolución con falla → vehículo `MANTENIMIENTO`. | `RentalService` |
| RN-06 | Un vehículo en `MANTENIMIENTO` o `RENTADO` no aparece como disponible ni puede rentarse. | Consultas de reportes + RN-01 |
| RN-07 | No se puede eliminar un cliente o un vehículo que tenga rentas asociadas. | `ON DELETE RESTRICT` + validación en servicio (HTTP 409) |
| RN-08 | El cambio manual de estado del vehículo solo permite `DISPONIBLE ↔ MANTENIMIENTO`. | `VehicleService` (HTTP 409) |
| RN-09 | El total de la renta se calcula con la tarifa congelada al momento de rentar: `total = max(fecha_fin_real − fecha_inicio, 1) × tarifa_diaria` (mínimo 1 día). | `RentalService.returnVehicle` (cálculo del total) |
| RN-10 | La placa del vehículo se guarda en mayúsculas y es única. | DTO + `VehicleService` + `ck_vehicle_plate_uc` / `uq_vehicle_plate` |

## 6. Códigos de respuesta HTTP previstos

| Situación | Código |
|---|---|
| Operación exitosa con cuerpo | 200 OK |
| Recurso creado | 201 Created |
| Eliminación correcta | 204 No Content |
| Datos de entrada inválidos (Bean Validation) | 400 Bad Request |
| Credenciales incorrectas o token ausente/inválido | 401 Unauthorized |
| Regla de negocio incumplida (vehículo no disponible, renta ya finalizada, etc.) | 409 Conflict |
| Recurso no encontrado | 404 Not Found |
| Error inesperado | 500 Internal Server Error |

## 7. Algoritmos y pseudocódigo de los procesos clave

### 7.1 Inicio de sesión (JWT)

```text
FUNCIÓN login(employeeNumber, password):
    empleado ← employeeRepository.findByEmployeeNumber(employeeNumber)
    SI empleado NO existe O NO bcrypt.matches(password, empleado.passwordHash):
        lanzar 401 "Credenciales inválidas"
    token ← JWT { subject: employeeNumber, nombre: empleado.fullName,
                  rol: "EMPLOYEE", iat: ahora, exp: ahora + 8h }
    devolver { token, employeeNumber, fullName, rol }
```

### 7.2 Registro de una renta

```text
FUNCIÓN registrarRenta(clientId, vehicleId, startDate, estimatedEndDate, empleadoAutenticado):
    cliente  ← clientRepository.findById(clientId)
    SI cliente  NO existe: lanzar 404 "Cliente no encontrado"
    vehiculo ← vehicleRepository.findById(vehicleId)
    SI vehiculo NO existe: lanzar 404 "Vehículo no encontrado"

    // RN-01: solo se renta un vehículo DISPONIBLE
    SI vehiculo.status ≠ DISPONIBLE:
        lanzar 409 "El vehículo no está disponible para renta (estado actual: " + vehiculo.status + ")"

    // RN-03: fechas coherentes
    SI startDate < HOY:              lanzar 400 "La fecha de inicio no puede ser anterior a hoy"
    SI estimatedEndDate ≤ startDate: lanzar 400 "La fecha de fin estimada debe ser posterior a la fecha de inicio"

    renta ← nueva Renta()
    renta.client           ← cliente
    renta.vehicle          ← vehiculo
    renta.employee         ← empleadoAutenticado
    renta.startDate        ← startDate
    renta.estimatedEndDate ← estimatedEndDate
    renta.dailyRate        ← vehiculo.dailyRate     // tarifa congelada (histórico)
    renta.status           ← ACTIVA
    renta.reportedFault    ← false

    vehiculo.status ← RENTADO                        // RN-02
    guardar(renta)                                   // misma transacción (@Transactional)
    devolver renta
```

### 7.3 Registro de una devolución

```text
FUNCIÓN registrarDevolucion(rentalId, returnDate, reportedFault, notes):
    renta ← rentalRepository.findById(rentalId)
    SI renta NO existe:            lanzar 404 "Renta no encontrada"
    SI renta.status = FINALIZADA:  lanzar 409 "La renta ya fue finalizada"
    SI returnDate < renta.startDate: lanzar 400 "La fecha de devolución no puede ser anterior a la fecha de inicio"

    dias  ← max( díasEntre(renta.startDate, returnDate), 1 )   // RN-09: mínimo 1 día
    total ← dias × renta.dailyRate

    renta.actualEndDate ← returnDate
    renta.totalAmount   ← total
    renta.status        ← FINALIZADA                            // RN-04
    renta.reportedFault ← reportedFault
    renta.returnNotes   ← notes

    // RN-05: el vehículo vuelve a estar disponible salvo que reporte falla
    SI reportedFault:
        renta.vehicle.status ← MANTENIMIENTO
    SINO:
        renta.vehicle.status ← DISPONIBLE

    guardar(renta)                                              // misma transacción (@Transactional)
    devolver renta
```

### 7.4 Reportes

```text
FUNCIÓN rentasRealizadas(desde, hasta):
    SELECT r, c.fullName, v.plate, e.fullName
      FROM rental r JOIN client c ... JOIN vehicle v ... JOIN employee e ...
     WHERE r.startDate BETWEEN desde AND hasta
     ORDER BY r.startDate DESC

FUNCIÓN rentasActivas():
    SELECT r, c.fullName, v.plate
      FROM rental r JOIN client c ... JOIN vehicle v ...
     WHERE r.status = 'ACTIVA'
     ORDER BY r.startDate DESC

FUNCIÓN vehiculosDisponibles():
    SELECT v, cat.name
      FROM vehicle v JOIN vehicle_category cat ...
     WHERE v.status = 'DISPONIBLE'
     ORDER BY v.plate
```

### 7.5 Cambio manual de estado del vehículo (RN-08)

```text
FUNCIÓN cambiarEstado(vehicleId, nuevoEstado):
    SI nuevoEstado = RENTADO:
        lanzar 409 "El estado RENTADO solo lo asigna el registro de una renta"
    vehiculo ← vehicleRepository.findById(vehicleId)   // 404 si no existe
    SI vehiculo.status = RENTADO:
        lanzar 409 "El vehículo está rentado; primero registre la devolución"
    vehiculo.status ← nuevoEstado
    guardar(vehiculo)
```
