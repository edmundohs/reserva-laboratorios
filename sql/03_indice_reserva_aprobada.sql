-- 03 · Impide dos reservas aprobadas con el mismo laboratorio, fecha y hora de inicio.
-- Mitiga el riesgo de doble reserva.
-- Límite: solo detecta coincidencias exactas de hora de inicio (funciona con bloques fijos).
-- Si se permiten rangos libres, hay que verificar el solapamiento al aprobar.

USE ReservaLab;
GO

CREATE UNIQUE INDEX UX_Reserva_Aprobada
ON Reserva (LaboratorioID, fecha, horaInicio)
WHERE estado = 'Aprobada';
GO
