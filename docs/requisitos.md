# Requisitos del sistema

Seis requisitos del proyecto: tres funcionales y tres no funcionales. Cada uno tiene un criterio de aceptación que permite escribir la prueba que lo comprueba.

| ID | Tipo | Descripción | Prioridad | Criterio de aceptación |
|---|---|---|---|---|
| RF-01 | Funcional | El estudiante debe poder iniciar sesión con su correo institucional y contraseña. | Alta | El sistema autentica con credenciales válidas y rechaza el acceso con credenciales inválidas, mostrando un mensaje de error. |
| RF-02 | Funcional | El estudiante debe poder solicitar la reserva de un laboratorio disponible, indicando fecha y hora. | Alta | Al enviar una solicitud con un horario libre, el sistema la registra con estado "pendiente" y la asocia al estudiante y al laboratorio elegido. |
| RF-03 | Funcional | El encargado de laboratorio debe poder aprobar o rechazar una solicitud de reserva. | Alta | Al aprobar o rechazar, el estado cambia de inmediato y, si fue aprobada, el horario queda bloqueado para nuevas solicitudes. |
| RNF-01 | No funcional (rendimiento) | La consulta de disponibilidad de un laboratorio debe responder con rapidez bajo carga normal. | Media-alta | El 95 % de las consultas responde en menos de 2 segundos, con hasta 100 usuarios concurrentes. |
| RNF-02 | No funcional (seguridad) | Las contraseñas de los usuarios deben almacenarse de forma segura. | Alta | Ninguna contraseña se guarda en texto plano; la inspección de la base de datos muestra que todas están cifradas con bcrypt. |
| RNF-03 | No funcional (disponibilidad) | El sistema debe estar disponible durante el horario académico. | Media | Disponibilidad de al menos 99 % durante 30 días, en el horario de 7:00 a 22:00. |
