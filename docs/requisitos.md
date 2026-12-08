# Requisitos del sistema

Requisitos del proyecto: los seis iniciales (RF-01 a RF-03 y RNF-01 a RNF-03) y los que se agregaron durante la construcción (RF-04 a RF-08, RNF-04 y RNF-05). Cada uno tiene un criterio de aceptación que permite escribir la prueba que lo comprueba.

| ID | Tipo | Descripción | Prioridad | Criterio de aceptación |
|---|---|---|---|---|
| RF-01 | Funcional | El estudiante debe poder iniciar sesión con su correo institucional y contraseña. | Alta | El sistema autentica con credenciales válidas y rechaza el acceso con credenciales inválidas, mostrando un mensaje de error. |
| RF-02 | Funcional | El estudiante debe poder solicitar la reserva de un laboratorio disponible, indicando fecha y hora. | Alta | Al enviar una solicitud con un horario libre, el sistema la registra con estado "pendiente" y la asocia al estudiante y al laboratorio elegido. |
| RF-03 | Funcional | El encargado de laboratorio debe poder aprobar o rechazar una solicitud de reserva. | Alta | Al aprobar o rechazar, el estado cambia de inmediato y, si fue aprobada, el horario queda bloqueado para nuevas solicitudes. |
| RNF-01 | No funcional (rendimiento) | La consulta de disponibilidad de un laboratorio debe responder con rapidez bajo carga normal. | Media-alta | El 95 % de las consultas responde en menos de 2 segundos, con hasta 100 usuarios concurrentes. |
| RNF-02 | No funcional (seguridad) | Las contraseñas de los usuarios deben almacenarse de forma segura. | Alta | Ninguna contraseña se guarda en texto plano; la inspección de la base de datos muestra que todas están cifradas con bcrypt. |
| RNF-03 | No funcional (disponibilidad) | El sistema debe estar disponible durante el horario académico. | Media | Disponibilidad de al menos 99 % durante 30 días, en el horario de 7:00 a 22:00. |
| RF-04 | Funcional | El estudiante debe poder cancelar una reserva propia pendiente o aprobada que aún no empieza. | Media | La reserva pasa a "cancelada" y el horario vuelve a figurar libre; una reserva ajena, ya iniciada o ya atendida se rechaza con mensaje. |
| RF-05 | Funcional | El administrador debe poder gestionar laboratorios y equipos (crear, editar, activar y desactivar). | Media | Con datos válidos el registro queda creado; un dato inválido o un código repetido se rechaza con mensaje. |
| RF-06 | Funcional | El administrador debe poder crear usuarios, activarlos, desactivarlos y desbloquearlos. | Media | La cuenta se crea con correo del dominio de su rol y contraseña de al menos 8 caracteres cifrada; el administrador no puede desactivar su propia cuenta. |
| RF-07 | Funcional | El administrador debe poder consultar el uso de los laboratorios por periodo. | Media | La ocupación de cada laboratorio es aprobadas ÷ (días × 15) × 100; un periodo inválido o de más de un año se rechaza. |
| RF-08 | Funcional | El estudiante debe ser notificado del resultado de su solicitud. | Baja | Cada decisión genera un aviso con laboratorio, fecha, hora y resultado (y motivo si se rechazó). En esta versión la notificación es simulada: se registra en el log. |
| RNF-04 | No funcional (seguridad) | La cuenta debe bloquearse tras intentos fallidos de inicio de sesión. | Alta | Al tercer fallo consecutivo la cuenta queda bloqueada hasta que el administrador la desbloquea. |
| RNF-05 | No funcional (integridad) | No pueden existir dos reservas aprobadas para el mismo laboratorio, fecha y hora. | Alta | La regla se aplica en el servicio y con el índice único filtrado `UX_Reserva_Aprobada` en la base. |
