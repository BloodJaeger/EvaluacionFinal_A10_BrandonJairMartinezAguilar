# 03. Diagrama Entidad-Relación (Mermaid)

El siguiente diagrama usa la notación *crow's foot* de Mermaid: `||--o{` significa "uno a muchos" (un registro del lado izquierdo se relaciona con cero o muchos del lado derecho).

```mermaid
erDiagram
    VEHICLE_CATEGORY ||--o{ VEHICLE : "clasifica"
    CLIENT   ||--o{ RENTAL : "solicita"
    VEHICLE  ||--o{ RENTAL : "es rentado en"
    EMPLOYEE ||--o{ RENTAL : "registra"

    VEHICLE_CATEGORY {
        bigint id PK "identity"
        varchar code UK "ECONOMICO | SEDAN | SUV"
        varchar name UK "nombre visible"
        varchar description "opcional"
        numeric base_daily_rate "tarifa sugerida > 0"
    }

    EMPLOYEE {
        bigint id PK "identity"
        varchar employee_number UK "usuario de login"
        varchar full_name "nombre completo"
        varchar password_hash "BCrypt"
        date birth_date "fecha de nacimiento"
        varchar phone "telefono"
        timestamptz created_at "fecha de registro"
    }

    CLIENT {
        bigint id PK "identity"
        varchar full_name "nombre completo"
        varchar address "direccion"
        date birth_date "fecha de nacimiento"
        varchar phone "telefono"
        timestamptz created_at "fecha de registro"
    }

    VEHICLE {
        bigint id PK "identity"
        varchar plate UK "placa en mayusculas"
        varchar model "marca y modelo"
        varchar characteristics "color, transmision, pasajeros"
        numeric daily_rate "tarifa diaria > 0"
        varchar status "DISPONIBLE | RENTADO | MANTENIMIENTO"
        bigint category_id FK "-> vehicle_category.id"
        timestamptz created_at "fecha de registro"
    }

    RENTAL {
        bigint id PK "identity"
        bigint client_id FK "-> client.id"
        bigint vehicle_id FK "-> vehicle.id"
        bigint employee_id FK "-> employee.id"
        date start_date "fecha de inicio"
        date estimated_end_date "fin estimado > start_date"
        date actual_end_date "fin real (NULL si ACTIVA)"
        numeric daily_rate "tarifa congelada al rentar"
        numeric total_amount "total (NULL si ACTIVA)"
        varchar status "ACTIVA | FINALIZADA"
        boolean reported_fault "falla reportada en devolucion"
        varchar return_notes "observaciones de devolucion"
        timestamptz created_at "fecha de registro"
    }
```

## Cardinalidades

| Relación | Cardinalidad | Explicación |
|---|---|---|
| `VEHICLE_CATEGORY` → `VEHICLE` | 1 : N | Una categoría agrupa muchos vehículos; un vehículo pertenece a una sola categoría (`category_id` NOT NULL, `ON DELETE RESTRICT`). |
| `CLIENT` → `RENTAL` | 1 : N | Un cliente puede tener muchas rentas (activas e históricas). |
| `VEHICLE` → `RENTAL` | 1 : N | Un vehículo acumula muchas rentas a lo largo del tiempo, pero **solo una activa** (garantizado con el índice único parcial `ux_rental_active_vehicle`). |
| `EMPLOYEE` → `RENTAL` | 1 : N | Un empleado registra muchas rentas. |

## Restricciones que refuerzan las reglas de negocio

| Restricción | Regla que protege |
|---|---|
| `ux_rental_active_vehicle` (índice único parcial `WHERE status = 'ACTIVA'`) | RN-01 / RN-02: un vehículo no puede tener dos rentas activas. |
| `ck_rental_closure` (`ACTIVA` ⇒ sin fecha real ni total; `FINALIZADA` ⇒ con ambos) | RN-04: no existen rentas "a medias". |
| `ck_rental_estimated` (`estimated_end_date > start_date`) | RN-03: periodo de renta válido. |
| `ck_rental_actual` (`actual_end_date >= start_date`) | RN-03: devolución no anterior al inicio. |
| `ck_vehicle_plate_uc` (`plate = UPPER(plate)`) | RN-10: placas normalizadas. |
| `fk_* ... ON DELETE RESTRICT` | RN-07: no se borra un cliente o vehículo con rentas. |
