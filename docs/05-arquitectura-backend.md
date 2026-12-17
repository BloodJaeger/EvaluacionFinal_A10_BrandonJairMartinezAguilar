# 05 · Arquitectura del Backend (Fase 2)

## 1. Stack y versiones

| Herramienta | Versión | Uso |
|---|---|---|
| Java | 21 (`<release>21</release>`) | Lenguaje del backend |
| Maven | 3.6.3+ (wrapper 3.9.16 incluido: `mvnw.cmd`) | Construcción y pruebas |
| Spring Boot | 4.2.0 | Web MVC, Data JPA, Security, Validation |
| PostgreSQL | 17 | Base de datos (scripts en `/database`) |
| JJWT | 0.13.0 | Generación y validación de tokens JWT |
| JUnit + Mockito + AssertJ | vía `spring-boot-starter-test` | Pruebas unitarias |

> El proyecto compila con `--release 21`, por lo que funciona con JDK 21 o superior
> (en el entorno de desarrollo se usó JDK 26).

## 2. Estructura de paquetes

```
com.rentavehiculos
├── RentalVehiclesApplication      (clase main)
├── config/
│   ├── JwtProperties              propiedades "jwt" de application.yml
│   └── SecurityConfig             filtro JWT, CORS, BCrypt, reglas de acceso
├── security/
│   ├── JwtService                 firmar / verificar tokens (HS256)
│   ├── JwtAuthenticationFilter    autentica la petición a partir del Bearer token
│   ├── JwtAuthenticationEntryPoint respuesta 401 en JSON
│   └── EmployeeUserDetailsService carga el empleado (login) para Spring Security
├── controller/                    capa REST (solo orquesta)
│   ├── AuthController, ClientController, VehicleController,
│   ├── VehicleCategoryController, RentalController, ReportController
├── service/                       lógica de negocio (clases concretas, sin interfaces)
│   ├── AuthService, CurrentEmployeeService, ClientService, VehicleCategoryService,
│   ├── VehicleService, RentalService (flujo crítico), ReportService
├── repository/                    Spring Data JPA (interfaces)
│   ├── EmployeeRepository, ClientRepository, VehicleCategoryRepository,
│   ├── VehicleRepository, RentalRepository
├── entity/                        mapeo JPA 1:1 con database/schema.sql
│   ├── Employee, Client, Vehicle, VehicleCategory, Rental
│   └── enums: VehicleStatus, RentalStatus, CategoryCode
├── dto/
│   ├── request/                   records con Bean Validation (entrada)
│   └── response/                  records de salida (con fábrica estática from(...))
└── exception/
    ├── ResourceNotFoundException  -> 404
    ├── BusinessRuleException      -> 409
    ├── InvalidCredentialsException-> 401
    └── GlobalExceptionHandler     @RestControllerAdvice (formato único de error)
```

## 3. Capas y responsabilidades

```
HTTP → Controller → Service → Repository → PostgreSQL
          ↑            ↑
        DTOs      entidades JPA
```

- **Controller**: recibe/valida DTOs (`@Valid`), delega en el servicio y define el
  código HTTP (`200`, `201`, `204`). No contiene reglas de negocio.
- **Service**: concentra las reglas de negocio y las transacciones (`@Transactional`).
  Devuelve DTOs, nunca entidades (evita exponer el modelo y problemas de carga perezosa).
- **Repository**: acceso a datos con Spring Data JPA. Las consultas usan
  `JOIN FETCH` / `@EntityGraph` porque `open-in-view` está desactivado.
- **DTO**: `record` inmutables. Las respuestas usan métodos estáticos
  `XxxResponse.from(entidad)` que actúan como mapeadores (sin librerías extra).
- **Excepciones**: las reglas de negocio lanzan `BusinessRuleException` (409) y los
  recursos inexistentes `ResourceNotFoundException` (404); `GlobalExceptionHandler`
  las traduce a un único JSON de error (`ApiErrorResponse`).

## 4. Seguridad (JWT)

```
POST /api/auth/login ──► AuthService valida BCrypt ──► JwtService genera token (8 h)
Cliente Angular ── Authorization: Bearer <token> ──► JwtAuthenticationFilter
      └─ token válido ──► SecurityContext (empleado EMPLOYEE) ──► Controller
      └─ token ausente/inválido ──► JwtAuthenticationEntryPoint ──► 401 JSON
```

- `SecurityConfig`: API **stateless** (sin sesión), CSRF desactivado (no hay cookies),
  CORS permitido para `http://localhost:*` y `http://127.0.0.1:*` (Angular en desarrollo).
- Público: `POST /api/auth/login`, `OPTIONS /**` y `/error`. Todo lo demás exige token.
- Rol único `EMPLOYEE` (no hay roles ni permisos granulares).
- Contraseñas: `BCryptPasswordEncoder`; los hashes de `data.sql` tienen prefijo `$2a$10$`.
- El `subject` del JWT es el **número de empleado** (usuario de login).
- El empleado que registra cada renta se obtiene del token (`CurrentEmployeeService`).

## 5. Endpoints REST

| Método | Ruta | Descripción | Códigos |
|---|---|---|---|
| POST | `/api/auth/login` | Inicio de sesión (público) | 200, 400, 401 |
| GET | `/api/auth/me` | Empleado dueño del token | 200 |
| GET | `/api/clients?name=` | Lista de clientes (filtro opcional) | 200 |
| GET | `/api/clients/{id}` | Detalle de cliente | 200, 404 |
| POST | `/api/clients` | Registrar cliente | 201, 400 |
| PUT | `/api/clients/{id}` | Actualizar cliente | 200, 400, 404 |
| DELETE | `/api/clients/{id}` | Eliminar cliente | 204, 404, 409 |
| GET | `/api/vehicles?status=&categoryId=` | Lista de vehículos (filtros opcionales) | 200 |
| GET | `/api/vehicles/{id}` | Detalle de vehículo | 200, 404 |
| POST | `/api/vehicles` | Registrar vehículo | 201, 400, 409 |
| PUT | `/api/vehicles/{id}` | Actualizar vehículo | 200, 400, 404, 409 |
| PATCH | `/api/vehicles/{id}/status` | Cambio manual de estado (DISPONIBLE ↔ MANTENIMIENTO) | 200, 404, 409 |
| DELETE | `/api/vehicles/{id}` | Eliminar vehículo | 204, 404, 409 |
| GET | `/api/vehicle-categories` | Catálogo de categorías | 200 |
| GET | `/api/vehicle-categories/{id}` | Detalle de categoría | 200, 404 |
| GET | `/api/rentals?status=` | Lista de rentas (filtro opcional) | 200 |
| GET | `/api/rentals/{id}` | Detalle de renta | 200, 404 |
| POST | `/api/rentals` | Registrar renta (vehículo DISPONIBLE → RENTADO) | 201, 400, 404, 409 |
| POST | `/api/rentals/{id}/return` | Registrar devolución y cerrar la renta | 200, 400, 404, 409 |
| GET | `/api/reports/rentals?status=&from=&to=` | Reporte de rentas realizadas | 200 |
| GET | `/api/reports/active-rentals` | Reporte de rentas activas | 200 |
| GET | `/api/reports/available-vehicles` | Reporte de vehículos disponibles | 200 |

Ejemplos de cuerpo:

```json
// POST /api/auth/login
{ "employeeNumber": "EMP001", "password": "Empleado123*" }

// POST /api/rentals
{ "clientId": 4, "vehicleId": 5, "startDate": "2026-12-16", "estimatedEndDate": "2026-12-19" }

// POST /api/rentals/{id}/return
{ "actualEndDate": "2026-12-18", "reportedFault": false, "returnNotes": "Sin novedades" }

// PATCH /api/vehicles/{id}/status
{ "status": "MANTENIMIENTO" }
```

## 6. Reglas de negocio implementadas

Los códigos `RN-xx` son los de `docs/01-requerimientos.md` (§5); la tabla indica
dónde queda implementada cada regla en el backend.

| Regla (docs/01) | Dónde | Comportamiento |
|---|---|---|
| RN-01, RN-06 | `RentalService.create` | Solo se renta un vehículo `DISPONIBLE` y sin otra renta `ACTIVA` (si no → 409) |
| RN-02 | `RentalService.create` | Al registrar la renta el vehículo pasa a `RENTADO` en la misma transacción |
| RN-09 (tarifa congelada) | `RentalService.create` | `rental.daily_rate` se copia del vehículo al crear la renta y ya no cambia |
| RN-03 | `RentalRequest` + `RentalService.create` | `start_date` no anterior a hoy (`@FutureOrPresent` → 400) y `estimated_end_date` posterior a `start_date` (regla de negocio → 409) |
| RN-04 | `RentalService.returnVehicle` | La renta debe estar `ACTIVA` (no se devuelve dos veces) y `actual_end_date` no puede ser anterior a `start_date` |
| RN-09 | `RentalService.returnVehicle` | `total = max(días reales, 1) × tarifa congelada` (mínimo un día, decisión D1) |
| RN-05 | `RentalService.returnVehicle` | Vehículo → `DISPONIBLE`, o `MANTENIMIENTO` si `reportedFault = true` |
| RN-08 | `VehicleService.updateStatus` | Solo `DISPONIBLE` ↔ `MANTENIMIENTO`; `RENTADO` nunca se asigna a mano ni se abandona sin devolución (409) |
| RN-10 | `VehicleService.create/update` + `VehicleRequest` | Placa normalizada a mayúsculas, formato `ABC-123`/`ABC-1234` y única (409 si se repite) |
| RN-07 (decisión D2) | `ClientService.delete`, `VehicleService.delete` | 409 si existen rentas en el histórico (no se borra historia) |

## 7. Formato de error y códigos HTTP

```json
{
  "timestamp": "2026-12-16T22:32:14.194285600Z",
  "status": 409,
  "error": "Regla de negocio",
  "message": "El vehículo con placa DEF-2345 no está disponible para renta (estado actual: RENTADO)",
  "path": "/api/rentals"
}
```

En errores de validación (`400`) se agrega `"fieldErrors": { "campo": "mensaje" }`.

| Excepción | HTTP | Origen |
|---|---|---|
| `ResourceNotFoundException` | 404 | Recurso inexistente |
| `BusinessRuleException` | 409 | Regla de negocio violada |
| `InvalidCredentialsException` | 401 | Login con credenciales incorrectas |
| `MethodArgumentNotValidException` | 400 | Bean Validation de los DTOs |
| `HttpMessageNotReadableException` / `MethodArgumentTypeMismatchException` | 400 | JSON mal formado o tipo inválido en la ruta |
| `DataIntegrityViolationException` | 409 | Restricciones de la base de datos (CHECK, UNIQUE, FK) |
| `Exception` | 500 | Error no controlado (se registra en el log) |

## 8. Configuración (`application.yml`)

| Variable de entorno | Valor por defecto | Descripción |
|---|---|---|
| `DB_HOST` | `localhost` | Host del PostgreSQL |
| `DB_PORT` | `5432` | Puerto (con Docker Compose es `5433`) |
| `DB_NAME` | `rental_vehicles` | Nombre de la base de datos |
| `DB_USERNAME` | `postgres` | Usuario de la base de datos |
| `DB_PASSWORD` | `postgres` | Contraseña del usuario |
| `JWT_SECRET` | clave de desarrollo (≥ 32 caracteres) | Clave HMAC-SHA256 del token |
| `JWT_EXPIRATION_HOURS` | `8` | Vigencia del token en horas |

El puerto de la API es `8080` (`server.port`). `ddl-auto: validate` significa que
Hibernate **no crea ni modifica tablas**: el esquema lo define `database/schema.sql`.
`open-in-view: false` obliga a que cada servicio obtenga todo lo que necesita dentro
de su transacción (las consultas de detalle usan `JOIN FETCH`).

## 9. Cómo ejecutar el backend

### 9.1 Preparar la base de datos (PostgreSQL local, sin Docker)

Si `psql` no está en el PATH, usa la ruta completa, por ejemplo
`C:\Program Files\PostgreSQL\17\bin\psql.exe`. Ubicado en la carpeta `database/`:

```powershell
psql -U postgres -h localhost -c "CREATE DATABASE rental_vehicles;"
psql -U postgres -h localhost -d rental_vehicles -f schema.sql
psql -U postgres -h localhost -d rental_vehicles -f data.sql
```

> Si tu usuario/contraseña de PostgreSQL no son `postgres`/`postgres`, define
> `DB_USERNAME` y `DB_PASSWORD` antes de arrancar el backend (ver 9.3).
> Alternativa con Docker Compose: `docker compose up -d` crea la base en el puerto
> `5433` con el usuario `rental_app` / contraseña `rental_app_2026`.

### 9.2 Compilar, probar y arrancar

```powershell
cd backend
.\mvnw.cmd clean test          # compila y ejecuta las 19 pruebas unitarias
.\mvnw.cmd spring-boot:run     # API en http://localhost:8080
```

O bien empaquetado:

```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\rental-vehicles-api-1.0.0.jar
```

### 9.3 Sobrescribir la conexión con variables de entorno

```powershell
$env:DB_PORT = '5433'; $env:DB_USERNAME = 'rental_app'; $env:DB_PASSWORD = 'rental_app_2026'
.\mvnw.cmd spring-boot:run
```

### 9.4 Credenciales semilla

| Usuario | Contraseña |
|---|---|
| `EMP001` | `Empleado123*` |
| `EMP002` | `Empleado123*` |
| `EMP003` | `Empleado123*` |

### 9.5 Prueba rápida con curl

```powershell
curl -s -X POST http://localhost:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{\"employeeNumber\":\"EMP001\",\"password\":\"Empleado123*\"}'
```

La respuesta trae `token`; en las siguientes peticiones se envía la cabecera
`Authorization: Bearer <token>`.

## 10. Pruebas unitarias

| Clase | Pruebas | Qué valida |
|---|---|---|
| `RentalServiceTest` | 13 | Renta exitosa (tarifa congelada, vehículo → RENTADO), rechazo si el vehículo está RENTADO / MANTENIMIENTO / con renta activa, fechas inválidas, 404 de cliente/vehículo/renta, devolución sin falla (5 × 28 = 140), con falla (vehículo → MANTENIMIENTO), mínimo un día (42.00), doble devolución, fecha real anterior al inicio |
| `AuthServiceTest` | 3 | Login correcto con BCrypt real (token + datos del empleado), contraseña incorrecta, empleado inexistente |
| `JwtServiceTest` | 3 | Generación/validación del token, rechazo de token alterado o con formato inválido, vigencia configurada |

Ejecución: `.\mvnw.cmd test` (reporte en `backend/target/surefire-reports`).

Además se ejecutó una **prueba de humo real** contra un PostgreSQL 17 temporal con
los scripts `schema.sql` + `data.sql`: login, `/me`, catálogos, renta + devolución sin
falla (total 84.00), devolución con falla (vehículo → MANTENIMIENTO, mínimo 1 día),
errores 400/401/404/409 y los tres reportes, todo con los códigos y cuerpos esperados.

## 11. Decisiones de diseño aplicadas (Fase 1 + Fase 2)

| Id | Decisión |
|---|---|
| D1 | `total = max(fecha_real − inicio, 1) × tarifa diaria congelada` (mínimo un día) |
| D2 | No se borran clientes ni vehículos con rentas registradas (409); el histórico se conserva |
| D3 | Categorías en tabla catálogo `vehicle_category` (no ENUM) |
| D4 | Servicios como clases concretas `@Service` (sin interfaces) para mantener el código simple |
| D6 | Fechas con tipo `DATE` (`LocalDate` en Java) |
| D7 | `ddl-auto: validate` y esquema único `public`; la fuente de verdad es `schema.sql` |
| D8 | DTOs como `record` con fábrica estática `from(...)` en lugar de MapStruct |
| D9 | `Instant` se serializa en ISO-8601 (Jackson 3 incluido en Spring Boot 4) |

## 12. Frontend que consume esta API (Fase 3)

El frontend Angular 22 vive en `frontend/` y consume todos los endpoints de este
documento: login, clientes, vehículos, rentas/devoluciones y reportes. En
desarrollo usa el proxy de Angular (`proxy.conf.json`, `/api` → `http://localhost:8080`);
el CORS del backend ya está habilitado para `http://localhost:4200` por si se
prefiere llamar a la API con la URL absoluta.

- Estructura, pantallas y ejecución: `frontend/README.md`.
- Casos de prueba manuales y recorrido de humo: `docs/06-guia-pruebas.md`.
