-- 01 · Tablas Usuario y Laboratorio.
-- Estudiante, encargado y administrador son roles (actores) de una misma tabla.

USE ReservaLab;
GO

CREATE TABLE Usuario (
    UsuarioID        INT IDENTITY(1,1) PRIMARY KEY,
    nombres          VARCHAR(60)  NOT NULL,
    apellidos        VARCHAR(60)  NOT NULL,
    correo           VARCHAR(100) NOT NULL UNIQUE,
    passwordHash     VARCHAR(255) NOT NULL,
    rol              VARCHAR(15)  NOT NULL
                     CHECK (rol IN ('Estudiante','Encargado','Administrador')),
    intentosFallidos TINYINT      NOT NULL DEFAULT 0,
    bloqueado        BIT          NOT NULL DEFAULT 0,
    activo           BIT          NOT NULL DEFAULT 1
);
GO

CREATE TABLE Laboratorio (
    LaboratorioID INT IDENTITY(1,1) PRIMARY KEY,
    codigo        VARCHAR(10)  NOT NULL UNIQUE,
    nombre        VARCHAR(100) NOT NULL,
    ubicacion     VARCHAR(100) NULL,
    capacidad     TINYINT      NOT NULL CHECK (capacidad > 0),
    EncargadoID   INT          NOT NULL,
    activo        BIT          NOT NULL DEFAULT 1,
    CONSTRAINT FK_Laboratorio_Encargado
        FOREIGN KEY (EncargadoID) REFERENCES Usuario(UsuarioID)
);
GO
