-- =====================================================================
-- Proyecto    : Sistema de Renta de Vehículos
-- Archivo     : reset.sql (script de reinicio, OPCIONAL)
-- Motor       : PostgreSQL 17
-- Descripción : Elimina todos los objetos del sistema para permitir
--               volver a ejecutar schema.sql y data.sql sobre una base
--               ya existente, sin necesidad de borrar el volumen Docker.
--
-- Ejecución (PowerShell, desde la raíz del proyecto):
--   Get-Content .\database\reset.sql -Raw |
--     docker exec -i rental-db psql -U rental_app -d rental_vehicles
-- =====================================================================

-- Se eliminan primero las tablas hijas (rental) por las llaves foráneas.
DROP TABLE IF EXISTS rental CASCADE;
DROP TABLE IF EXISTS vehicle CASCADE;
DROP TABLE IF EXISTS vehicle_category CASCADE;
DROP TABLE IF EXISTS client CASCADE;
DROP TABLE IF EXISTS employee CASCADE;

-- Alternativa recomendada: recrear todo desde cero con Docker
--   docker compose down -v ; docker compose up -d
