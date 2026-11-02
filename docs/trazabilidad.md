# Trazabilidad

## Matriz requisito - prueba

Cada fila conecta un requisito con la condición medible que decide si se cumple y con el caso de prueba que lo verifica.

| ID | Resumen del requisito | Criterio de aceptación | Caso de prueba | Resultado esperado |
|---|---|---|---|---|
| RF-01 | Inicio de sesión con correo institucional | Autentica válidas, rechaza inválidas | CP-01: Login con credenciales correctas e incorrectas | Acceso concedido solo con credenciales correctas |
| RF-02 | Solicitud de reserva de laboratorio | Solicitud queda registrada como "pendiente" | CP-02: Solicitar un horario libre | Reserva creada con estado pendiente, asociada a estudiante y laboratorio |
| RF-03 | Aprobación o rechazo de reserva por el encargado | Estado cambia y horario se bloquea si es aprobada | CP-03: Aprobar una solicitud pendiente | Estado pasa a "aprobada"; el horario deja de estar disponible |
| RNF-01 | Tiempo de respuesta en consulta de disponibilidad | ≤ 2 s en percentil 95 con 100 usuarios concurrentes | CP-04: Prueba de carga con 100 usuarios simultáneos | 95 % de las respuestas en ≤ 2 s |
| RNF-02 | Cifrado de contraseñas | Todas las contraseñas cifradas con bcrypt | CP-05: Inspeccionar la base de datos de usuarios | Ninguna contraseña legible en texto plano |
| RNF-03 | Disponibilidad del sistema | ≥ 99 % de uptime en 30 días (7:00-22:00) | CP-06: Monitoreo de uptime durante 30 días | Uptime registrado ≥ 99 % |

La cadena completa es: Necesidad → Requisito → Caso de prueba → Aceptación.

## Trazabilidad entre documentos

Cada ítem del backlog se sigue hasta su requisito, su caso de uso y las tablas que lo sostienen.

| Backlog | Requisito | Caso de uso | Tabla(s) de la base de datos |
|---|---|---|---|
| 1 · Iniciar sesión | RF-01, RNF-02 | Precondición de todos los casos de uso | Usuario |
| 2 · Ver disponibilidad por fecha y hora | RNF-01 | CU-01 | Laboratorio, Reserva |
| 3 · Solicitar reserva | RF-02 | CU-02 · «include» CU-07 | Reserva |
| 4 · Aprobar o rechazar solicitudes | RF-03 | CU-04 · «include» CU-08 · «extend» CU-09 | Reserva, Usuario |
| 5 · Notificar aprobación o rechazo | Por especificar | CU-08 | Reserva |
| 6 · Registrar laboratorios y equipos | Por especificar | CU-05 | Laboratorio, Equipo |
| 7 · Cancelar una reserva aprobada | Por especificar | CU-03 | Reserva |
| 8 · Reporte de uso por laboratorio y horario | Por especificar | CU-06 | Reserva, Laboratorio |
| Transversal | RNF-03 | Todo el sistema | — |

Los ítems marcados como "Por especificar" ya tienen caso de uso, pero todavía no tienen un requisito funcional con criterio de aceptación.
