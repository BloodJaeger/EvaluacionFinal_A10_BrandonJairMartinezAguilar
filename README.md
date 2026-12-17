# Sistema de Renta de Vehículos

## 1. Introducción
Una empresa dedicada a la renta de vehículos requiere un sistema web que permita gestionar clientes, vehículos y operaciones de renta, así como consultar información relevante del negocio.

El objetivo es desarrollar una solución funcional que permita administrar el proceso de renta, desde la disponibilidad del vehículo hasta su devolución, incorporando autenticación mediante JWT y reportes básicos.

El proyecto integra conocimientos de análisis, modelado, programación orientada a objetos, Java, bases de datos, servicios web, frontend, seguridad, pruebas y control de versiones.

En esta versión, todos los usuarios tendrán el rol `EMPLOYEE`. Los parámetros generales del negocio podrán mantenerse mediante archivo `properties` o directamente en la base de datos, sin contar con una interfaz para su administración.

---

## 2. Objetivos específicos
- Analizar las necesidades del negocio e identificar los requerimientos.
- Identificar y modelar las entidades, atributos y relaciones del sistema.
- Elaborar los diagramas necesarios para representar la solución.
- Diseñar la base de datos relacional.
- Implementar la lógica para clientes, vehículos, rentas y devoluciones.
- Desarrollar servicios REST.
- Implementar autenticación mediante JWT.
- Desarrollar la interfaz web.
- Implementar validaciones y reglas de negocio.
- Incorporar reportes básicos.
- Desarrollar pruebas para validar el funcionamiento de la solución.
- Utilizar Git para el control de versiones.
- Utilizar Docker para ejecutar la base de datos de forma local.

---

## 3. Descripción del negocio
La empresa ofrece el servicio de renta temporal de vehículos a sus clientes.

El proceso comienza cuando un cliente de forma presencial solicita un vehículo. El empleado consulta la disponibilidad, selecciona el vehículo correspondiente y registra el periodo de renta. Mientras la renta se encuentra activa, el vehículo no puede ser asignado a otra operación.

Al finalizar el periodo, se registra la devolución y el vehículo vuelve a estar disponible.

**Flujo general:**
> Cliente → Selección de vehículo → Disponibilidad → Renta → Devolución → Liberación del vehículo

---

## 4. Servicios ofrecidos

### 4.1 Renta de vehículos
Es el servicio principal de la empresa. Permite asignar un vehículo a un cliente durante un periodo determinado, aplicando la tarifa correspondiente y registrando la operación.

### 4.2 Categorías de vehículos
Los vehículos se clasifican en diferentes categorías, por ejemplo:
- Económico
- Sedán
- SUV

Las categorías pueden utilizarse para diferenciar características y tarifas.

### 4.3 Gestión de vehículos
El sistema deberá mantener la información necesaria de los vehículos que forman parte de la flotilla, incluyendo sus características, categoría, tarifa y estado actual.

El estado del vehículo determinará si puede ser asignado a una nueva renta. Al momento de iniciar el periodo se deberá mostrar el estado actual del vehículo y al finalizar se deberá poder actualizarlo. Si el vehículo muestra fallas mecánicas, no deberá estar disponible para rentar.

### 4.4 Gestión de clientes
El sistema deberá mantener la información necesaria para identificar y administrar a los clientes que utilizan el servicio de renta.

Los datos específicos serán:
- Nombre completo
- Dirección
- Fecha de nacimiento
- Número telefónico

### 4.5 Rentas y devoluciones
Cada operación de renta deberá relacionar un cliente, un vehículo y un periodo determinado.

Al finalizar la operación, se registrará la devolución y se actualizará el estado y la disponibilidad del vehículo.

### 4.6 Reportes
Los reportes deberán proporcionar información operativa, tales como:
- Rentas realizadas.
- Rentas activas.
- Disponibilidad de vehículos.

---

## 5. Seguridad y acceso
El sistema deberá utilizar autenticación mediante JWT (JSON Web Token). El empleado iniciará sesión mediante sus credenciales y, después de autenticarse correctamente, utilizará el token para acceder a las funcionalidades protegidas del sistema.

En la versión únicamente existirá el rol: `EMPLOYEE`

El empleado podrá realizar las operaciones habituales del sistema, incluyendo:
- Gestionar clientes.
- Gestionar vehículos.
- Registrar rentas.
- Registrar devoluciones.
- Consultar disponibilidad.
- Consultar reportes.

El `EMPLOYEE` deberá tener:
- Nombre completo
- Número de empleado
- Fecha de nacimiento
- Número telefónico

Al no existir rol administrativo, deberá existir 1 o más empleados en la base de datos.

La administración de roles adicionales y permisos avanzados queda fuera del alcance de esta versión.

---

## 6. Alcance de la versión
La solución deberá contemplar:
- Backend.
- Frontend.
- Base de datos relacional.
- Servicios REST.
- Autenticación mediante JWT.
- Reglas de negocio y validaciones.
- Reportes básicos.
- Pruebas unitarias.
- Control de versiones mediante Git.
- Docker para ejecutar la base de datos de forma local.

La solución deberá ejecutarse completamente en un entorno local. Docker se utilizará únicamente como mecanismo para facilitar la ejecución de la base de datos.

---

## 7. Consideraciones técnicas
La solución deberá ser desarrollada utilizando Java con Maven y Angular, para aplicar los conocimientos adquiridos durante la formación, procurando mantener una estructura clara y separada de responsabilidades.

Se espera que el alumno considere, entre otros aspectos:
- Separación adecuada de responsabilidades.
- Uso de DTOs cuando sean necesarios.
- Validación de datos de entrada.
- Manejo centralizado de errores.
- Aplicación de principios SOLID.
- Uso adecuado de patrones y buenas prácticas.
- Pruebas unitarias y de integración según corresponda.
- Refactorización del código cuando se identifiquen oportunidades de mejora.
- Protección de endpoints de acuerdo con los roles definidos.

Las decisiones técnicas específicas serán responsabilidad del alumno y deberán justificarse de acuerdo con las necesidades del proyecto.

---

## 8. Inicio del proyecto
Este documento constituye el punto de partida para el equipo encargado del análisis y desarrollo de la solución.

A partir de la información proporcionada, el alumno deberá definir los requerimientos detallados, reglas de negocio, entidades, relaciones, diagramas, estructura de datos y diseño técnico necesarios para construir el sistema.

Las decisiones de diseño deberán responder a las necesidades del negocio y podrán evolucionar conforme avance el proyecto y se obtenga mayor detalle durante las etapas de análisis y desarrollo.

El objetivo final es construir una solución web funcional para la gestión de renta de vehículos, integrando los conocimientos adquiridos durante la formación en un escenario realista y cercano a un proyecto empresarial.

---

## 9. README del Proyecto (Obligatorio)
El proyecto deberá incluir un archivo `README.md` correctamente documentado.

Este archivo es obligatorio y deberá contener como mínimo la siguiente información:
- Herramientas utilizadas (Versión de Java, Manejador de Base De Datos, etc.).
- Instrucciones de configuración.
- Forma de ejecución del proyecto.
- Explicación general del sistema.
- Descripción de los patrones de diseño utilizados (con diagramas si es posible).

> **Importante:** En caso de no incluir el archivo README, el proyecto no podrá ser considerado para evaluación.

---

## 10. Puntos de entrega a evaluar
Se describen los puntos que deberán ser entregados en uno o varios repositorios GIT (GitHub o GitLab) público:

1. **Base de datos**
   - 1.1 Archivo DDL
   - 1.2 Archivo DML
2. **Backend**
   - 2.1 Proyecto Java/Maven con todos los endpoints necesarios
3. **Frontend**
   - 3.1 Proyecto Angular con todas las pantallas necesarias
4. **Documentación técnica**
   - 4.1 Documento con todos los pasos previos a la codificación (diagramas, algoritmos, pseudocódigo, etc.).
   - 4.2 Documento de pasos (puede ser lo mismo que el readme) que se debe seguir para probar el aplicativo. En caso de que falte algo o que algo no funcione correctamente en cualquier punto de DB, backend o frontend, se debe especificar aquí.
   - 4.3 Descripción de funcionalidad y requerimientos.

---

## 11. Versiones a utilizar
Para estandarizar las entregas de los proyectos, se recomienda utilizar las siguientes versiones:

1. **Base de datos:** se recomienda utilizar el docker compose adjunto
   - 1.1 PostgreSQL 17
2. **Backend**
   - 2.1 Java 21
   - 2.2 Maven 3.6.3 o superior
   - 2.3 Spring Boot 4.2.0
3. **Frontend**
   - 3.1 Angular 22
   - 3.2 Node.js 24 LTS

---

## 12. Documentación y avance del proyecto

### 12.1 Documentos disponibles

| Documento | Contenido |
|---|---|
| `docs/01-requerimientos.md` | Requerimientos funcionales (RF-01..13) y reglas de negocio (RN-01..10) |
| `docs/02-modelo-datos.md` | Modelo relacional, diccionario de datos y decisiones de diseño |
| `docs/03-diagrama-er.md` | Diagrama entidad-relación (Mermaid) |
| `docs/04-diagramas-flujo.md` | Diagramas de flujo: renta, devolución, autenticación |
| `docs/05-arquitectura-backend.md` | Arquitectura, endpoints, seguridad JWT, pruebas y ejecución del backend |
| `docs/06-guia-pruebas.md` | Guía de pruebas manuales: casos por RF/RN, códigos HTTP esperados y recorrido de humo |
| `frontend/README.md` | Frontend Angular 22: requisitos, ejecución, estructura y notas de diseño |
| `database/schema.sql` | DDL: tablas, restricciones e índices (fuente de verdad del esquema) |
| `database/data.sql` | DML: datos semilla (empleados, clientes, vehículos, rentas) |
| `database/reset.sql` | Reinicio limpio de la base de datos |
| `docker-compose.yml` | PostgreSQL 17 en Docker (opcional; alternativa al PostgreSQL local) |

### 12.2 Estado por fases

- **Fase 1 — Base de datos y documentación:** completada y validada contra PostgreSQL 17.
- **Fase 2 — Backend (Spring Boot 4.2.0 + Java 21 + JWT):** completado; 19 pruebas
  unitarias en verde y prueba de humo real de todos los endpoints.
- **Fase 3 — Frontend Angular 22:** completada en `frontend/` (login, panel, clientes,
  vehículos, rentas, reportes; interceptores JWT/401, guard de rutas y proxy `/api` →
  `localhost:8080`). Verificada con Node.js 24 / npm 11: `npm install`, `npm run build`
  (compilación AOT estricta sin errores) y `npm start` con login real a través del proxy.
- **Fase 4 — README final y guía de pruebas:** completada (README, `docs/05` y
  `docs/06-guia-pruebas.md`, además del `frontend/README.md`).

### 12.3 Inicio rápido (PostgreSQL local + backend)

```powershell
# 1) Base de datos (desde la carpeta database/; si psql no esta en el PATH,
#    usar la ruta completa, p. ej. C:\Program Files\PostgreSQL\17\bin\psql.exe)
psql -U postgres -h localhost -c "CREATE DATABASE rental_vehicles;"
psql -U postgres -h localhost -d rental_vehicles -f schema.sql
psql -U postgres -h localhost -d rental_vehicles -f data.sql

# 2) Backend (desde la carpeta backend/)
.\mvnw.cmd clean test        # compila y ejecuta las pruebas unitarias
.\mvnw.cmd spring-boot:run   # API en http://localhost:8080
```

- Credenciales semilla: `EMP001` / `EMP002` / `EMP003` con contraseña `Empleado123*`.
- Si tu usuario o contraseña de PostgreSQL no son `postgres`/`postgres`, defínelos
  antes de arrancar: `$env:DB_USERNAME = '...'; $env:DB_PASSWORD = '...'`
  (también se pueden usar `DB_HOST`, `DB_PORT`, `DB_NAME`).
- Si prefieres Docker: `docker compose up -d` levanta PostgreSQL 17 en el puerto
  `5433` con el usuario `rental_app` / `rental_app_2026`; en ese caso arranca el
  backend con `$env:DB_PORT = '5433'`, `$env:DB_USERNAME = 'rental_app'` y
  `$env:DB_PASSWORD = 'rental_app_2026'`.
- Detalle de endpoints, seguridad y decisiones: ver `docs/05-arquitectura-backend.md`.

### 12.4 Inicio rápido (frontend Angular 22)

Con la base de datos y el backend ya en ejecución (paso 12.3):

```powershell
# Node.js 24.15+ LTS y npm 11 requeridos (Angular 22)
cd frontend
npm install
npm start            # http://localhost:4200
```

- El servidor de desarrollo usa `proxy.conf.json`: las peticiones a `/api` se
  reenvían a `http://localhost:8080` (sin problemas de CORS).
- Inicia sesión con `EMP001` / `Empleado123*`.
- Compilación de producción: `npm run build` → `dist/rental-frontend/browser`.
- Estructura, pantallas y notas de diseño: ver `frontend/README.md`.
- Recorrido paso a paso para la exposición y pruebas manuales: ver
  `docs/06-guia-pruebas.md`.