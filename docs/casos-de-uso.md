# Casos de uso

## Diagrama

![Diagrama de casos de uso del sistema de reserva de laboratorios](diagramas/03_casos_uso_sistema.png)

Lectura: solicitar una reserva siempre valida la disponibilidad (*include*); aprobar o rechazar siempre notifica el resultado (*include*) y solo pide el motivo si se rechaza (*extend*). El servicio de correo es un actor no humano y queda fuera de la frontera del sistema. Iniciar sesión (CU-10) y gestionar usuarios (CU-11) se agregaron al implementar la aplicación; antes figuraban solo como precondición.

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
| CU-10 | Iniciar sesión | Los tres roles | Entra a la pantalla de su rol; al tercer fallo la cuenta se bloquea. |
| CU-11 | Gestionar usuarios | Administrador | Crea, activa, desactiva y desbloquea cuentas. |

## Especificación textual

Las fichas de los 11 casos de uso (identificador y nombre, actor principal, precondición, flujo básico, flujos alternativos, postcondición y criterio de aceptación) están en [especificacion-casos-de-uso.md](especificacion-casos-de-uso.md). Reemplazan a las fichas iniciales de CU-02 y CU-04, que se reescribieron según el comportamiento real de la aplicación (por ejemplo, la notificación se simula en el log y no se reintenta).
