# Frontend — Sistema de Renta de Vehículos (Angular 22)

Interfaz web del sistema. Consume la API REST del backend (Spring Boot) con
autenticación JWT y está construida con **Angular 22**, componentes standalone,
**signals** y formularios reactivos. El proyecto es **zoneless** (sin `zone.js`),
igual que el valor por defecto de Angular 21/22.

## 1. Requisitos

- **Node.js 24.15+ LTS** (Angular 22 exige `^22.22.3 || ^24.15.0 || >=26.0.0`).
- **npm** 11 o superior (se instala junto con Node.js).
- Backend en ejecución en `http://localhost:8080` (ver `docs/05-arquitectura-backend.md`).

## 2. Instalación y ejecución

```powershell
cd frontend
npm install
npm start          # ng serve -> http://localhost:4200
```

- El servidor de desarrollo usa **`proxy.conf.json`**: todas las peticiones a `/api`
  se reenvían a `http://localhost:8080`, por lo que no hay problemas de CORS.
- Compilación de producción: `npm run build` (salida en `dist/rental-frontend/browser`).

Credenciales semilla: `EMP001`, `EMP002` o `EMP003` con contraseña `Empleado123*`.

## 3. Pantallas

| Ruta | Pantalla | Funcionalidad |
|---|---|---|
| `/login` | Inicio de sesión | Única ruta pública; obtiene el JWT (`POST /api/auth/login`) |
| `/dashboard` | Panel | Contadores y listas rápidas (rentas activas, vehículos disponibles) |
| `/clients` | Clientes | Listado con búsqueda, alta, edición y baja |
| `/vehicles` | Vehículos | Listado con filtros, alta, edición, baja y cambio manual de estado |
| `/rentals` | Rentas | Registro de rentas y devoluciones (flujo crítico) |
| `/reports` | Reportes | Rentas realizadas (con filtros), rentas activas y vehículos disponibles |

## 4. Estructura de carpetas

```
src/
├─ index.html
├─ main.ts                     bootstrapApplication(App, appConfig)
├─ styles.css                  estilos globales (botones, tablas, badges, toast)
└─ app/
   ├─ app.ts                   componente raíz (solo router-outlet)
   ├─ app.config.ts            providers: router + HttpClient + interceptores
   ├─ app.routes.ts            rutas perezosas (loadComponent) + authGuard
   ├─ core/
   │  ├─ api.config.ts         API_BASE_URL = '/api'
   │  ├─ models/               interfaces que reflejan los DTO del backend
   │  ├─ services/             AuthService, ClientService, VehicleService,
   │  │                        RentalService, ReportService, NotificationService,
   │  │                        TokenStorageService
   │  ├─ interceptors/         jwt.interceptor.ts, error.interceptor.ts
   │  ├─ guards/               auth.guard.ts
   │  └─ utils/                format.util.ts, http-error.util.ts
   └─ features/
      ├─ shell/                barra lateral + barra superior + toast
      ├─ login/                inicio de sesión
      ├─ dashboard/            panel general
      ├─ clients/              gestión de clientes
      ├─ vehicles/             gestión de vehículos
      ├─ rentals/              rentas y devoluciones
      └─ reports/              reportes
```

## 5. Notas de diseño

- **Token JWT:** `TokenStorageService` guarda el token y el empleado en
  `localStorage`. `jwtInterceptor` agrega `Authorization: Bearer <token>` a todas
  las peticiones. Está separado de `AuthService` para evitar una dependencia
  circular (`AuthService` → `HttpClient` → interceptor).
- **Sesión expirada:** si el backend responde `401`, `errorInterceptor` limpia la
  sesión y redirige a `/login`.
- **Rutas protegidas:** `authGuard` exige token para entrar a `Shell` y sus hijas.
- **Reglas de negocio en la interfaz** (numeración de `docs/01-requerimientos.md`):
  solo se ofrecen vehículos `DISPONIBLE` (RN-01), el botón de mantenimiento solo
  alterna `DISPONIBLE` ↔ `MANTENIMIENTO` (RN-08) y la vista previa de la devolución
  aplica la misma fórmula del backend (RN-09: días con mínimo 1 × tarifa congelada).
- **Errores del backend:** `extractErrorMessage` lee el formato `ApiErrorResponse`
  (mensaje general o `fieldErrors`) y lo muestra en el toast/alert.
- **API base:** si el frontend se sirve desde otro origen (sin proxy), cambia
  `API_BASE_URL` a `'http://localhost:8080/api'` en `src/app/core/api.config.ts`.

## 6. Nota de verificación

Verificado con **Node.js 24.24.0** y **npm 11.21.3** (Angular 22 exige Node 24.15+):

- `npm install`: 246 paquetes instalados sin errores.
- `npm run build`: compilación AOT estricta sin errores ni advertencias; bundle inicial
  ~274 kB (73 kB comprimido) y un chunk diferido por cada pantalla.
- `npm start`: servidor de desarrollo en `http://localhost:4200`, proxy funcional
  (`POST http://localhost:4200/api/auth/login` → 200 con JWT) y fallback de rutas
  (`/rentals` sirve `index.html`).
- El recorrido de humo por la API (`docs/06-guia-pruebas.md` §5) se ejecutó contra el
  backend real con PostgreSQL 17: los códigos 200/204/400/401/409 coinciden con la
  matriz de casos CP-01 a CP-28.
