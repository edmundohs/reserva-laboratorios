-- 04 - Datos de demostracion para probar la aplicacion.
-- Se puede ejecutar varias veces: actualiza lo que ya existe y crea lo que falta.
-- Requiere haber ejecutado antes los scripts 00 a 03.
-- Contrasena de TODOS los usuarios de demostracion: Demo12345
--   admin.demo@uni.edu.pe        (Administrador)
--   encargado.demo@uni.edu.pe    (Encargado de LAB-01, LAB-02 y LAB-03)
--   estudiante.demo@uni.pe   (Estudiante)
--   estudiante2.demo@uni.pe  (Estudiante)
-- Regla de correos: estudiantes @uni.pe; encargados y administradores @uni.edu.pe.
-- Las contrasenas se guardan cifradas con bcrypt; aqui solo aparece el hash.

USE ReservaLab;
GO

SET NOCOUNT ON;

-- ---------- Usuarios ----------
-- Si una version anterior de este script creo el encargado o el administrador con @uni.pe,
-- se les cambia el correo (conservan su id y sus laboratorios).
UPDATE Usuario SET correo = 'encargado.demo@uni.edu.pe'
WHERE correo = 'encargado.demo@uni.pe'
  AND NOT EXISTS (SELECT 1 FROM Usuario WHERE correo = 'encargado.demo@uni.edu.pe');
UPDATE Usuario SET correo = 'admin.demo@uni.edu.pe'
WHERE correo = 'admin.demo@uni.pe'
  AND NOT EXISTS (SELECT 1 FROM Usuario WHERE correo = 'admin.demo@uni.edu.pe');

DECLARE @u TABLE (nombres VARCHAR(60), apellidos VARCHAR(60), correo VARCHAR(100), rol VARCHAR(15), hash VARCHAR(255));
INSERT INTO @u (nombres, apellidos, correo, rol, hash) VALUES
    ('Admin', 'Demo', 'admin.demo@uni.edu.pe', 'Administrador', '$2a$10$6ZzGM8BzfOy4xBXrBZBh2eGxfv/8a5EM7rsmuGVChRtS0QYF4lX3O'),
    ('Encargado', 'Demo', 'encargado.demo@uni.edu.pe', 'Encargado', '$2a$10$78/aVWsPj93hXTSoNqTFjOZMGwBkk75TfCMkC6ChMZ7X6iHlPyIpC'),
    ('Estudiante', 'Demo', 'estudiante.demo@uni.pe', 'Estudiante', '$2a$10$6ir/erSeoE9uvMCjajqsW.O5mN1QkgoOoxhqUNysKOH3VkWBNG9Ga'),
    ('Estudiante', 'Demo Dos', 'estudiante2.demo@uni.pe', 'Estudiante', '$2a$10$2oXLtvcVQqVE8tJJL2W4yuA1QqGesNPnR3gObczWFSBPHMMzih2Xu');

UPDATE x
SET x.passwordHash = u.hash, x.rol = u.rol, x.nombres = u.nombres, x.apellidos = u.apellidos,
    x.intentosFallidos = 0, x.bloqueado = 0, x.activo = 1
FROM Usuario x
JOIN @u u ON u.correo = x.correo;

INSERT INTO Usuario (nombres, apellidos, correo, passwordHash, rol)
SELECT u.nombres, u.apellidos, u.correo, u.hash, u.rol
FROM @u u
WHERE NOT EXISTS (SELECT 1 FROM Usuario x WHERE x.correo = u.correo);

-- ---------- Laboratorios (el encargado de demostracion queda a cargo de los tres) ----------
DECLARE @enc INT = (SELECT UsuarioID FROM Usuario WHERE correo = 'encargado.demo@uni.edu.pe');

DECLARE @l TABLE (codigo VARCHAR(10), nombre VARCHAR(100), ubicacion VARCHAR(100), capacidad TINYINT);
INSERT INTO @l (codigo, nombre, ubicacion, capacidad) VALUES
    ('LAB-01', 'Laboratorio de Circuitos Electricos', 'Pabellon A - Piso 1', 30),
    ('LAB-02', 'Laboratorio de Electronica Digital',  'Pabellon A - Piso 2', 25),
    ('LAB-03', 'Laboratorio de Telecomunicaciones',   'Pabellon B - Piso 1', 20);

UPDATE x
SET x.EncargadoID = @enc, x.activo = 1
FROM Laboratorio x
JOIN @l l ON l.codigo = x.codigo;

INSERT INTO Laboratorio (codigo, nombre, ubicacion, capacidad, EncargadoID)
SELECT l.codigo, l.nombre, l.ubicacion, l.capacidad, @enc
FROM @l l
WHERE NOT EXISTS (SELECT 1 FROM Laboratorio x WHERE x.codigo = l.codigo);

-- ---------- Equipos ----------
DECLARE @e TABLE (lab VARCHAR(10), codigo VARCHAR(20), nombre VARCHAR(100));
INSERT INTO @e (lab, codigo, nombre) VALUES
    ('LAB-01', 'EQ-001', 'Osciloscopio digital'),
    ('LAB-01', 'EQ-002', 'Fuente de poder regulable'),
    ('LAB-01', 'EQ-003', 'Multimetro de banco'),
    ('LAB-02', 'EQ-004', 'Kit FPGA de desarrollo'),
    ('LAB-02', 'EQ-005', 'Analizador logico'),
    ('LAB-03', 'EQ-006', 'Analizador de espectro'),
    ('LAB-03', 'EQ-007', 'Generador de senales');

INSERT INTO Equipo (LaboratorioID, codigo, nombre)
SELECT lb.LaboratorioID, e.codigo, e.nombre
FROM @e e
JOIN Laboratorio lb ON lb.codigo = e.lab
WHERE NOT EXISTS (SELECT 1 FROM Equipo x WHERE x.codigo = e.codigo);
GO

PRINT 'Datos de demostracion listos. Contrasena de los usuarios de demo: Demo12345';
GO
