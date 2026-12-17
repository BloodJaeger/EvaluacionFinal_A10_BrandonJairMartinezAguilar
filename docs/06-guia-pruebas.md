# 06 — Guía de pruebas manuales

Documento de apoyo para la validación y la exposición del sistema. Relaciona cada
regla de negocio con casos de prueba concretos, indica el resultado esperado
(código HTTP y cambio de estado) y propone recorridos de humo por la interfaz y
por la API.

> Referencias: requerimientos y reglas en `docs/01-requerimientos.md`
> (RF-01..RF-13, RN-01..RN-10); endpoints y códigos HTTP en
> `docs/05-arquitectura-backend.md` (§5 y §7).

## 1. Preparación del entorno

```powershell
# 1) Base de datos (desde database/; si psql no está en el PATH, usar la ruta completa)
psql -U postgres -h localhost -c "CREATE DATABASE rental_vehicles;"
psql -U postgres -h localhost -d rental_vehicles -f schema.sql
psql -U postgres -h localhost -d rental_vehicles -f data.sql

# 2) Backend (desde backend/)
.\mvnw.cmd clean test          # 19 pruebas unitarias
.\mvnw.cmd spring-boot:run     # API en http://localhost:8080

# 3) Frontend (desde frontend/; requiere Node.js 24.15+)
npm install
npm start                      # http://localhost:4200 (proxy /api -> :8080)
```

> Si `psql` pide contraseña, defínela antes con `$env:PGPASSWORD = '...'`. El backend usa
> por defecto `postgres`/`postgres` en `localhost:5432`; para otras credenciales hay que
> arrancarlo con `$env:DB_PASSWORD = '...'` (también admiten `DB_USERNAME`, `DB_PORT`,
> `DB_HOST` y `DB_NAME`).

Empleados semilla: `EMP001`, `EMP002` y `EMP003`, contraseña `Empleado123*`.
Empleados semilla: `EMP001`, `EMP002` y `EMP003`, contraseña `Empleado123*`.

Datos semilla relevantes (`database/data.sql`):

| Tabla | Contenido |
|---|---|
| `vehicle_category` | 3 categorías: `ECONOMICO`, `SEDAN`, `SUV` |
| `employee` | 3 empleados |
| `client` | 4 clientes |
| `vehicle` | 8 vehículos: 5 `DISPONIBLE` (`ABC-1234` 28.00, `GHI-3456` 25.00, `MNO-7890` 42.00, `PQR-3456` 44.00, `STU-4567` 68.00), 1 `RENTADO` (`DEF-2345` 45.00) y 2 `MANTENIMIENTO` (`JKL-5678` 27.00, `VWX-6789` 65.00) |
| `rental` | 3 rentas: 1 `ACTIVA` (Juan Carlos Pérez con `DEF-2345`) y 2 `FINALIZADAS` (140.00 sin falla y 325.00 con falla) |

Las fechas de las rentas semilla usan `CURRENT_DATE`, por lo que siempre quedan
relativas al día en que se carga `data.sql`. Para repetir la carga desde cero
(desde `database/`):

```powershell
psql -U postgres -h localhost -d rental_vehicles -f reset.sql     # elimina las tablas
psql -U postgres -h localhost -d rental_vehicles -f schema.sql    # las vuelve a crear
psql -U postgres -h localhost -d rental_vehicles -f data.sql      # recarga los datos semilla
```

## 2. Pruebas automatizadas (JUnit 5 + Mockito)

```powershell
cd backend
.\mvnw.cmd clean test
```

Resultado esperado: **19 pruebas, 0 fallos, BUILD SUCCESS**.

| Clase | Pruebas | Cobertura funcional |
|---|---|---|
| `RentalServiceTest` | 13 | Renta con vehículo `DISPONIBLE` (tarifa congelada, renta `ACTIVA`, vehículo `RENTADO`); rechazo con vehículo `RENTADO` o en `MANTENIMIENTO`; rechazo si `estimated_end_date` no es posterior a `start_date`; rechazo si ya existe renta activa; 404 de cliente y de vehículo; devolución sin falla (total = días × tarifa, vehículo `DISPONIBLE`); devolución con falla (vehículo `MANTENIMIENTO`); cobro mínimo de 1 día (decisión D1); segunda devolución rechazada; fecha real anterior al inicio rechazada; 404 de renta |
| `AuthServiceTest` | 3 | Login correcto (token + datos del empleado), contraseña que no coincide con el hash BCrypt y número de empleado inexistente |
| `JwtServiceTest` | 3 | Generación del token con el número de empleado como `subject`, rechazo de tokens con formato inválido o firma alterada y vigencia configurada en segundos |

## 3. Casos de prueba manuales

Los casos se pueden ejecutar desde la interfaz; cuando se indica "API", la interfaz
no ofrece esa acción (por diseño) y se prueba con `curl`/`Invoke-RestMethod`
(ver §5).

| CP | Escenario (regla) | Cómo se provoca | Resultado esperado |
|---|---|---|---|
| CP-01 | Login correcto | `/login` con `EMP001` / `Empleado123*` | 200 + JWT; redirige a `/dashboard` y muestra el nombre del empleado |
| CP-02 | Login con contraseña incorrecta | `EMP001` / `otraClave` | 401; mensaje de credenciales inválidas en la tarjeta de login |
| CP-03 | Acceso sin sesión | Abrir `/vehicles` sin haber iniciado sesión; API: `GET /api/clients` sin token | La UI redirige a `/login` (authGuard); la API responde 401 |
| CP-04 | Listar clientes | Pantalla **Clientes** | 200; se muestran los 4 clientes semilla |
| CP-05 | Crear cliente válido | **Clientes → Nuevo cliente** con todos los campos | 201; el cliente aparece en la tabla y se muestra el toast de éxito |
| CP-06 | Validación de cliente | Teléfono `abc` (o nombre vacío) | 400 con `fieldErrors`; el mensaje del campo se muestra y no se guarda |
| CP-07 | Editar cliente | **Editar** en un cliente, cambiar dirección y guardar | 200; la fila muestra la dirección nueva |
| CP-08 | Eliminar cliente sin rentas | **Eliminar** en *Ana Lucía Vargas Cordero* | 204; el cliente desaparece del listado |
| CP-09 | Eliminar cliente con rentas (RN-07) | **Eliminar** en *Juan Carlos Pérez Morales* | 409; toast con el mensaje del backend y el cliente se mantiene |
| CP-10 | Crear vehículo válido (RN-10) | **Vehículos → Nuevo vehículo**: placa `xyz-123`, categoría SUV, tarifa 70 | 201; se guarda como `XYZ-123` en estado `DISPONIBLE` |
| CP-11 | Placa duplicada (RN-10) | Crear vehículo con placa `abc-1234` | 409; mensaje de placa ya registrada |
| CP-12 | Placa con formato inválido | Crear vehículo con placa `12-AB` | 400; mensaje de validación de placa |
| CP-13 | Filtros de vehículos | Filtrar por estado `DISPONIBLE` y por categoría `SUV` | 200; la tabla solo muestra los vehículos que cumplen el filtro |
| CP-14 | Enviar a mantenimiento (RN-06, RN-08) | Botón **Mantenimiento** en `GHI-3456` (confirmar) | 200; badge `Mantenimiento`; deja de aparecer en *Vehículos disponibles* del panel y de los reportes |
| CP-15 | Devolver a disponible (RN-08) | Botón **Disponible** en `GHI-3456` | 200; badge `Disponible` y vuelve a los disponibles |
| CP-16 | Cambio manual a `RENTADO` (RN-08) | API: `PATCH /api/vehicles/{id}/status` con `{"status":"RENTADO"}` | 409; "El estado RENTADO solo se asigna automáticamente al registrar una renta" |
| CP-17 | Cambiar estado de un vehículo rentado (RN-08) | API: `PATCH` sobre `DEF-2345` con `{"status":"MANTENIMIENTO"}` | 409; no se puede cambiar hasta registrar la devolución |
| CP-18 | Registrar renta (RN-01, RN-02) | **Rentas → Nueva renta**: cliente + `ABC-1234`, inicio hoy, fin hoy + 2 | 201; renta `ACTIVA`; `ABC-1234` pasa a `RENTADO` y desaparece de los disponibles |
| CP-19 | Rentar un vehículo no disponible (RN-01, RN-06) | API: `POST /api/rentals` con el id de `DEF-2345` (rentado) y de `JKL-5678` (mantenimiento) | 409; mensaje indicando que el vehículo no está disponible |
| CP-20 | Fin estimado inválido (RN-03) | Fin estimado igual o anterior a la fecha de inicio | 409 desde el backend (la UI lo avisa antes con un toast) |
| CP-21 | Inicio en el pasado (RN-03) | Inicio con fecha de ayer | 400 (`@FutureOrPresent`); la UI lo bloquea con un toast |
| CP-22 | Devolución sin falla (RN-04, RN-05, RN-09) | **Registrar devolución** con fecha real = inicio + 2 días | 200; total = 2 × tarifa congelada; renta `FINALIZADA`; vehículo `DISPONIBLE` |
| CP-23 | Devolución el mismo día (RN-09, decisión D1) | Devolver con la fecha de inicio como fecha real | 200; total = 1 × tarifa (mínimo un día facturable) |
| CP-24 | Devolución con falla (RN-05) | Marcar "Reportar falla mecánica" y escribir observaciones | 200; el vehículo pasa a `MANTENIMIENTO` y la renta queda con badge `Falla` |
| CP-25 | Segunda devolución (RN-04) | API: `POST /api/rentals/{id}/return` sobre una renta `FINALIZADA` | 409; no se permite devolver dos veces |
| CP-26 | Fecha real anterior al inicio (RN-03) | Devolver con fecha anterior a la fecha de inicio | 409 desde el backend (la vista previa del total no se muestra) |
| CP-27 | Tarifa congelada (RN-09) | Rentar `MNO-7890` (42.00); editar el vehículo y subir la tarifa a 50.00; devolver a los 2 días | 200; el total usa 42.00 (la tarifa del momento de la renta) |
| CP-28 | Reportes | Pantalla **Reportes**: pestaña de rentas con y sin filtros, rentas activas y vehículos disponibles | 200; con datos semilla: 3 rentas, 1 activa y 5 vehículos disponibles |

## 4. Recorrido de humo por la interfaz (para la exposición)

1. Abrir `http://localhost:4200` → redirige a `/login`. Iniciar sesión con `EMP001` / `Empleado123*`.
2. **Panel:** verificar los contadores (1 renta activa, 5 vehículos disponibles, 3 rentas registradas con los datos semilla).
3. **Clientes:** crear un cliente nuevo y buscar por nombre. Intentar borrar a *Juan Carlos Pérez Morales* → el sistema muestra el rechazo (409) porque tiene rentas.
4. **Vehículos:** filtrar por `DISPONIBLE`; enviar un vehículo a mantenimiento y devolverlo a disponible; crear un vehículo nuevo.
5. **Rentas → Nueva renta:** elegir el cliente recién creado y un vehículo disponible; fechas: hoy → hoy + 2. Confirmar. Señalar en pantalla que el vehículo ya no está en la lista de disponibles.
6. Intentar rentar de nuevo el mismo vehículo (no aparece en la lista): explicar que la regla RN-01 la aplica el backend aunque se llame a la API directamente.
7. **Rentas → Registrar devolución** sobre la renta creada: fecha real = hoy + 2, sin falla. Verificar el total (2 × tarifa) y que el vehículo vuelve a `DISPONIBLE`.
8. Repetir el flujo marcando "Reportar falla mecánica": el vehículo queda en `MANTENIMIENTO` y la renta muestra el badge `Falla`.
9. **Reportes:** generar el reporte de rentas con filtro por estado y rango de fechas; revisar las pestañas de rentas activas y vehículos disponibles.
10. **Cerrar sesión** y comprobar que `/dashboard` vuelve a pedir login.

## 5. Recorrido de humo por la API (PowerShell)

Con el backend en ejecución (`http://localhost:8080`) y los datos semilla cargados:

```powershell
$api = 'http://localhost:8080/api'

# 1) Login: obtener el token JWT
$login = Invoke-RestMethod -Method Post -Uri "$api/auth/login" -ContentType 'application/json' `
  -Body (@{ employeeNumber = 'EMP001'; password = 'Empleado123*' } | ConvertTo-Json)
$headers = @{ Authorization = "Bearer $($login.token)" }

# 2) Empleado dueño del token y vehículos disponibles
(Invoke-RestMethod -Uri "$api/auth/me" -Headers $headers).fullName
$vehicles = Invoke-RestMethod -Uri "$api/vehicles?status=DISPONIBLE" -Headers $headers
"Vehículos disponibles: $($vehicles.Count)"          # 5 con datos semilla

# 3) Crear un cliente
$client = Invoke-RestMethod -Method Post -Uri "$api/clients" -Headers $headers -ContentType 'application/json' `
  -Body (@{ fullName = 'Cliente Prueba'; address = 'Av. Siempre Viva 123'; birthDate = '1990-05-20'; phone = '0991112222' } | ConvertTo-Json)

# 4) Registrar una renta (hoy -> hoy + 2 días)
$today = (Get-Date).ToString('yyyy-MM-dd')
$end   = (Get-Date).AddDays(2).ToString('yyyy-MM-dd')
$body  = @{ clientId = $client.id; vehicleId = $vehicles[0].id; startDate = $today; estimatedEndDate = $end } | ConvertTo-Json
$rental = Invoke-RestMethod -Method Post -Uri "$api/rentals" -Headers $headers -ContentType 'application/json' -Body $body
"Renta $($rental.id) -> estado $($rental.status) / vehículo $($rental.vehicle.status)"   # ACTIVA / RENTADO

# 5) Intentar rentar el mismo vehículo otra vez -> 409 (RN-01)
try { Invoke-RestMethod -Method Post -Uri "$api/rentals" -Headers $headers -ContentType 'application/json' -Body $body }
catch { "HTTP $([int]$_.Exception.Response.StatusCode)" }

# 6) Devolución con la fecha real -> total = 2 x tarifa congelada
$return = Invoke-RestMethod -Method Post -Uri "$api/rentals/$($rental.id)/return" -Headers $headers -ContentType 'application/json' `
  -Body (@{ actualEndDate = $end; reportedFault = $false; returnNotes = 'Sin novedades' } | ConvertTo-Json)
"Total: $($return.totalAmount) / renta $($return.status) / vehículo $($return.vehicle.status)"

# 7) Cambio manual a RENTADO -> 409 (RN-08)
try { Invoke-RestMethod -Method Patch -Uri "$api/vehicles/$($vehicles[0].id)/status" -Headers $headers -ContentType 'application/json' -Body (@{ status = 'RENTADO' } | ConvertTo-Json) }
catch { "HTTP $([int]$_.Exception.Response.StatusCode)" }

# 8) Reportes
"Rentas activas: $((Invoke-RestMethod -Uri "$api/reports/active-rentals" -Headers $headers).Count)"
"Disponibles: $((Invoke-RestMethod -Uri "$api/reports/available-vehicles" -Headers $headers).Count)"
```

Notas:

- `Invoke-RestMethod` lanza una excepción en respuestas 4xx/5xx; el código HTTP se lee
  con `$_.Exception.Response.StatusCode`. Para inspeccionar el **cuerpo JSON** de un
  error se puede usar `curl.exe`, Postman o el inspector del navegador.
- Sin token, cualquier endpoint (salvo `/api/auth/login`) responde **401** con el
  formato `ApiErrorResponse` descrito en `docs/05-arquitectura-backend.md` (§7).
- En Windows PowerShell 5.1 no envuelvas la llamada en `@(...)`:
  `@(Invoke-RestMethod ...)` devuelve un arreglo de un solo elemento que a su vez
  contiene el arreglo real (`.Count` daría 1 y `Where-Object` no recorrería nada).
  Usa la asignación directa `$vehiculos = Invoke-RestMethod ...`, como en el script
  anterior.

## 6. Lista de verificación previa a la entrega

- [ ] Base de datos creada en PostgreSQL 17 con `schema.sql` y `data.sql` (3 empleados, 4 clientes, 8 vehículos, 3 rentas).
- [ ] `.\mvnw.cmd clean test` en `backend/` → **19 pruebas, 0 fallos**.
- [ ] Backend arrancado en `http://localhost:8080` (`POST /api/auth/login` responde 200 con token).
- [ ] Frontend instalado y servido en `http://localhost:4200` (`npm install` + `npm start`).
- [ ] Casos CP-01 a CP-03 (autenticación) y CP-18 a CP-28 (flujo de rentas, devoluciones y reportes) ejecutados sin desviaciones.
- [ ] Repositorio Git con los commits del avance y `README.md` actualizado.

> Si algún caso de los que cambian datos (rentas, devoluciones, mantenimiento) deja la
> base en un estado distinto al semilla, se puede volver al punto de partida con
> `reset.sql` + `schema.sql` + `data.sql`.


