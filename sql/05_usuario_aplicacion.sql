-- 05_usuario_aplicacion.sql
-- Crea (o repara) el inicio de sesion que usa la aplicacion para conectarse a ReservaLab.
-- Ejecutar en SSMS DESPUES de restaurar el backup o de correr los scripts 00 a 04.
-- Cambia la clave por una propia y usa la misma en db.properties (db.user / db.password).
-- Es seguro ejecutarlo mas de una vez.

USE master;
GO
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'reservalab_app')
    CREATE LOGIN reservalab_app WITH PASSWORD = 'CAMBIAR_POR_UNA_CLAVE_FUERTE', CHECK_POLICY = OFF;
GO

USE ReservaLab;
GO
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'reservalab_app')
    -- Tras restaurar un backup en otro servidor el usuario queda "huerfano": se vuelve a enlazar.
    ALTER USER reservalab_app WITH LOGIN = reservalab_app;
ELSE
    CREATE USER reservalab_app FOR LOGIN reservalab_app;
GO
ALTER ROLE db_datareader ADD MEMBER reservalab_app;
ALTER ROLE db_datawriter ADD MEMBER reservalab_app;
GO

-- Verificacion: debe devolver una fila con reservalab_app.
SELECT dp.name AS usuario_bd, sp.name AS login_servidor
FROM sys.database_principals dp
JOIN sys.server_principals sp ON dp.sid = sp.sid
WHERE dp.name = 'reservalab_app';
GO
