# Casos de uso

## Diagrama

![Diagrama de casos de uso del sistema de reserva de laboratorios](img/casos-de-uso.png)

Lectura: solicitar una reserva siempre valida la disponibilidad (*include*); aprobar o rechazar siempre notifica el resultado (*include*) y solo pide el motivo si se rechaza (*extend*). El servicio de correo es un actor no humano y queda fuera de la frontera del sistema. La autenticación se declara como precondición, no como caso de uso suelto.

## Casos de uso y resultado observable

| ID | Caso de uso | Actor / relación | Resultado observable para el actor |
|---|---|---|---|
| CU-01 | Consultar disponibilidad | Estudiante | Ve qué horarios de un laboratorio están libres. |
| CU-02 | Solicitar reserva | Estudiante · «include» CU-07 | Obtiene una solicitud registrada como "pendiente". |
| CU-03 | Cancelar reserva | Estudiante | Su reserva queda cancelada y el horario se libera. |
| CU-04 | Aprobar o rechazar solicitud | Encargado · «include» CU-08 · «extend» CU-09 | La solicitud pasa a "aprobada" o "rechazada". |
| CU-05 | Gestionar laboratorios y equipos | Administrador | El catálogo queda actualizado. |
| CU-06 | Ver reporte de uso | Administrador | Obtiene el uso por laboratorio y horario. |
| CU-07 | Validar disponibilidad | Incluido por CU-02 (siempre se ejecuta) | Se confirma que el horario no está ocupado. |
| CU-08 | Notificar resultado | Incluido por CU-04 · Servicio de correo | El estudiante recibe la decisión sobre su solicitud. |
| CU-09 | Registrar motivo de rechazo | Extiende CU-04 (solo si se rechaza) | El estudiante conoce por qué fue rechazada. |

## CU-02 · Solicitar reserva de laboratorio

**Actor principal:** Estudiante

**Precondición:** El estudiante está autenticado con su correo institucional y el laboratorio está activo en el catálogo.

**Flujo básico**

1. El estudiante selecciona laboratorio, fecha y hora.
2. El sistema valida la disponibilidad del horario (CU-07).
3. El sistema muestra el resumen de la solicitud y pide confirmación.
4. El estudiante confirma.
5. El sistema registra la solicitud con estado "pendiente", asociada al estudiante y al laboratorio.
6. El sistema informa al estudiante que la solicitud quedó registrada.

**Flujos alternativos**

- **2a.** El horario está ocupado: el sistema lo indica, propone horarios libres del mismo laboratorio y vuelve al paso 1.
- **2b.** La fecha ya pasó o está fuera del horario de atención: el sistema lo informa y vuelve al paso 1.
- **2c.** El estudiante ya tiene una solicitud pendiente en ese mismo horario: el sistema no permite duplicarla y lo informa.
- **4a.** El estudiante cancela en la confirmación: no se registra nada y el caso termina.

**Postcondición:** Existe una solicitud en estado "pendiente", visible para el encargado del laboratorio.

**Criterio de aceptación:** Un estudiante autenticado, sin capacitación previa, completa la solicitud sobre un horario libre en menos de 3 minutos en su primer uso, y queda registrada como "pendiente".

## CU-04 · Aprobar o rechazar solicitud de reserva

**Actor principal:** Encargado de laboratorio

**Actor secundario:** Servicio de correo institucional (envía la notificación)

**Precondición:** El encargado está autenticado y existe al menos una solicitud pendiente de su laboratorio.

**Flujo básico**

1. El encargado abre la lista de solicitudes pendientes de su laboratorio.
2. Selecciona una solicitud y revisa estudiante, fecha y hora.
3. El encargado aprueba la solicitud.
4. El sistema cambia el estado a "aprobada" y bloquea el horario para nuevas solicitudes.
5. El sistema notifica al estudiante el resultado (CU-08).
6. El sistema confirma al encargado que la decisión quedó registrada.

**Flujos alternativos**

- **3a.** El encargado rechaza: el sistema solicita el motivo (CU-09), cambia el estado a "rechazada", mantiene libre el horario y continúa en el paso 5.
- **4a.** El horario fue aprobado para otra solicitud mientras tanto: el sistema no aprueba, informa el conflicto y deja la solicitud pendiente de revisión.
- **5a.** Falla el envío de la notificación: el sistema conserva la decisión, deja registro del fallo y reintenta el envío.

**Postcondición:** La solicitud queda en estado "aprobada" o "rechazada"; si fue aprobada, el horario ya no aparece disponible; el estudiante fue notificado.

**Criterio de aceptación:** Al aprobar, el estado cambia de inmediato y el horario deja de aparecer disponible; la notificación al estudiante se envía en menos de 1 minuto.
