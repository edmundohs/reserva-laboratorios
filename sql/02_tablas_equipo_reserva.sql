-- 02 · Tablas Equipo y Reserva.
-- Requiere haber ejecutado antes 01_tablas_usuario_laboratorio.sql.

USE ReservaLab;
GO

CREATE TABLE Equipo (
    EquipoID      INT IDENTITY(1,1) PRIMARY KEY,
    LaboratorioID INT          NOT NULL,
    codigo        VARCHAR(20)  NOT NULL UNIQUE,
    nombre        VARCHAR(100) NOT NULL,
    activo        BIT          NOT NULL DEFAULT 1,
    CONSTRAINT FK_Equipo_Laboratorio
        FOREIGN KEY (LaboratorioID) REFERENCES Laboratorio(LaboratorioID)
);
GO

CREATE TABLE Reserva (
    ReservaID      INT IDENTITY(1,1) PRIMARY KEY,
    EstudianteID   INT          NOT NULL,
    LaboratorioID  INT          NOT NULL,
    fecha          DATE         NOT NULL,
    horaInicio     TIME(0)      NOT NULL,
    horaFin        TIME(0)      NOT NULL,
    estado         VARCHAR(10)  NOT NULL DEFAULT 'Pendiente'
                   CHECK (estado IN ('Pendiente','Aprobada','Rechazada','Cancelada')),
    motivoRechazo  VARCHAR(200) NULL,
    fechaSolicitud DATETIME     NOT NULL DEFAULT GETDATE(),
    fechaDecision  DATETIME     NULL,
    DecididoPorID  INT          NULL,
    CONSTRAINT CK_Reserva_Horas CHECK (horaFin > horaInicio),
    CONSTRAINT FK_Reserva_Estudiante
        FOREIGN KEY (EstudianteID)  REFERENCES Usuario(UsuarioID),
    CONSTRAINT FK_Reserva_Laboratorio
        FOREIGN KEY (LaboratorioID) REFERENCES Laboratorio(LaboratorioID),
    CONSTRAINT FK_Reserva_DecididoPor
        FOREIGN KEY (DecididoPorID) REFERENCES Usuario(UsuarioID)
);
GO
