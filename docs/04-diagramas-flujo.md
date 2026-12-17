# 04. Diagramas de Flujo y Secuencia (Mermaid)

Los diagramas están escritos en Mermaid y se visualizan directamente en GitHub, GitLab o en VS Code (extensión *Markdown Preview Mermaid Support*).

## 4.1 Flujo general del negocio

```mermaid
flowchart LR
    A["Cliente solicita vehículo"] --> B["Empleado inicia sesión (JWT)"]
    B --> C["Consulta vehículos DISPONIBLES"]
    C --> D{"¿Hay vehículo apto?"}
    D -- No --> E["Informar al cliente / fin"]
    D -- Sí --> F["Registrar renta: cliente + vehículo + fechas"]
    F --> G["Vehículo pasa a RENTADO"]
    G --> H["Renta ACTIVA"]
    H --> I["Cliente devuelve el vehículo"]
    I --> J{"¿Reporta falla mecánica?"}
    J -- Sí --> K["Vehículo pasa a MANTENIMIENTO"]
    J -- No --> L["Vehículo pasa a DISPONIBLE"]
    K --> M["Renta FINALIZADA con total calculado"]
    L --> M
    M --> N["Liberación del vehículo"]
```

## 4.2 Estados del vehículo

```mermaid
stateDiagram-v2
    [*] --> DISPONIBLE : alta del vehículo
    DISPONIBLE --> RENTADO : registrar renta (RN-01 / RN-02)
    RENTADO --> DISPONIBLE : devolución sin falla (RN-05)
    RENTADO --> MANTENIMIENTO : devolución con falla (RN-05)
    DISPONIBLE --> MANTENIMIENTO : cambio manual (RN-08)
    MANTENIMIENTO --> DISPONIBLE : reparación terminada (RN-08)

    note right of RENTADO
        No se puede asignar a otra renta.
        El cambio manual no puede poner
        un vehículo en RENTADO.
    end note

    note right of MANTENIMIENTO
        No disponible para renta.
    end note
```

## 4.3 Ciclo de vida de la renta

```mermaid
stateDiagram-v2
    [*] --> ACTIVA : registrarRenta()
    ACTIVA --> FINALIZADA : registrarDevolucion()
    note right of ACTIVA
        actual_end_date = NULL
        total_amount    = NULL
    end note
    note right of FINALIZADA
        actual_end_date >= start_date
        total_amount = max(fin - inicio, 1) * daily_rate
    end note
    FINALIZADA --> [*]
```

## 4.4 Secuencia: inicio de sesión y consumo de un endpoint protegido

```mermaid
sequenceDiagram
    autonumber
    actor E as Empleado
    participant FE as Frontend (Angular)
    participant FJ as JwtAuthenticationFilter
    participant AC as AuthController / AuthService
    participant DB as PostgreSQL

    E->>FE: Ingresa número de empleado y contraseña
    FE->>AC: POST /api/auth/login {employeeNumber, password}
    AC->>DB: SELECT * FROM employee WHERE employee_number = ?
    DB-->>AC: empleado (con password_hash)
    AC->>AC: BCrypt.matches(password, hash) + genera JWT (HS256)
    AC-->>FE: 200 { token, employeeNumber, fullName, role }
    FE->>FE: Guarda el token en localStorage

    E->>FE: Accede a "Vehículos"
    FE->>FJ: GET /api/vehicles (Authorization: Bearer <token>)
    FJ->>FJ: Valida firma, expiración y carga EmployeeDetails
    FJ->>DB: (no aplica) continúa la cadena de filtros
    FJ-->>FE: 200 [ ...vehículos... ]

    Note over FE,FJ: Si el token no existe, es inválido o expiró → 401
    FJ-->>FE: 401 Unauthorized
    FE->>FE: Borra el token y redirige a /login
```

## 4.5 Secuencia: registrar renta y registrar devolución

```mermaid
sequenceDiagram
    autonumber
    actor E as Empleado
    participant FE as Frontend (Angular)
    participant RC as RentalController
    participant RS as RentalService
    participant VR as VehicleRepository
    participant RR as RentalRepository
    participant DB as PostgreSQL

    E->>FE: Selecciona cliente, vehículo y fechas
    FE->>RC: POST /api/rentals (JWT)
    RC->>RS: register(request, empleadoAutenticado)
    RS->>VR: findById(vehicleId)
    VR-->>RS: vehículo (status = DISPONIBLE)
    RS->>RS: valida estado y fechas (RN-01, RN-03)
    RS->>RS: crea renta ACTIVA con dailyRate congelada
    RS->>VR: save(vehículo.status = RENTADO)
    RS->>RR: save(renta)
    RR->>DB: COMMIT (transacción única)
    RS-->>RC: RentaResponse
    RC-->>FE: 201 Created
    FE-->>E: Muestra mensaje "Renta registrada"

    Note over E,DB: ... días después ...

    E->>FE: Registra devolución (fecha, falla, observaciones)
    FE->>RC: POST /api/rentals/{id}/return (JWT)
    RC->>RS: registerReturn(id, request)
    RS->>RR: findById(id)
    RR-->>RS: renta ACTIVA
    RS->>RS: valida estado y fecha (RN-04) y calcula total (RN-09)
    RS->>VR: save(vehículo → DISPONIBLE o MANTENIMIENTO) (RN-05)
    RS->>RR: save(renta → FINALIZADA + total)
    RR->>DB: COMMIT (transacción única)
    RS-->>RC: RentaResponse
    RC-->>FE: 200 OK
    FE-->>E: Muestra "Devolución registrada" con total
```

## 4.6 Flujo de navegación del frontend

```mermaid
flowchart TD
    L["/login"] -->|credenciales OK, guarda JWT| D["/dashboard"]
    L -->|401| L
    D --> C["/clientes"]
    D --> V["/vehículos"]
    D --> R["/rentas"]
    D --> P["/reportes"]
    R -->|"Nueva renta"| R
    R -->|"Registrar devolución"| R
    C & V & R & P -->|falta token / expirado| L
    D -->|"Cerrar sesión"| L
```
