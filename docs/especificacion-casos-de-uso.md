# Especificación de casos de uso

Fichas textuales de los 11 casos de uso del sistema, en el formato de la Sesión 05 (identificador y nombre, actor principal, precondición, flujo básico, flujos alternativos, postcondición y criterio de aceptación). Describen lo que **hace la aplicación implementada**: los mensajes y reglas salen del código de la capa `service`. El diagrama está en `docs/diagramas/03_casos_uso_sistema.png`.

**Convenciones.** *Horario* = bloque de una hora entre las 07:00 y las 22:00 (15 bloques por día). La notificación (CU-08) está **simulada**: `NotificadorLog` escribe el aviso en el registro de la aplicación; no se envía correo real.

---

## CU-01 · Consultar disponibilidad

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-01 · Consultar disponibilidad |
| Actor principal | Estudiante |
| Relaciones | — |
| Precondición | El estudiante inició sesión (CU-10) y existe al menos un laboratorio activo. |

**Flujo básico**

1. El estudiante abre la pestaña «Disponibilidad y reserva» y elige un laboratorio activo y una fecha.
2. El sistema calcula los 15 bloques de una hora entre las 07:00 y las 22:00.
3. El sistema marca cada bloque como LIBRE, OCUPADO (aprobado para otra persona), MI_SOLICITUD (pendiente propia), MI_RESERVA (aprobada propia) o PASADO.
4. El sistema muestra la cuadrícula; el estudiante puede escoger un bloque libre para continuar con CU-02.

**Flujos alternativos y excepciones**

- 1a. No hay laboratorios activos: la lista aparece vacía y no se puede consultar.
- 3a. La fecha es anterior a hoy: todos los bloques aparecen como PASADO.

**Postcondición:** No cambia ningún dato.

**Criterio de aceptación:** Para cualquier laboratorio y fecha, el sistema muestra los 15 bloques con su estado correcto (prueba automática de horarios). RNF-01: el 95 % de las consultas responde en menos de 2 s con 100 usuarios (prueba de carga CP-04, pendiente).

---

## CU-02 · Solicitar reserva

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-02 · Solicitar reserva |
| Actor principal | Estudiante |
| Relaciones | «include» CU-07 Validar disponibilidad |
| Precondición | El estudiante inició sesión (CU-10) y el laboratorio elegido está activo. |

**Flujo básico**

1. El estudiante elige laboratorio, fecha y un bloque libre, y pulsa «Solicitar reserva».
2. El sistema pide confirmación y el estudiante acepta.
3. El sistema verifica rol, laboratorio activo, bloque válido (hora exacta entre 07:00 y 22:00) y horario futuro.
4. El sistema valida la disponibilidad del horario (CU-07).
5. El sistema registra la solicitud en estado Pendiente, asociada al estudiante y al laboratorio.
6. El sistema informa que la solicitud quedó pendiente hasta que el encargado la apruebe.

**Flujos alternativos y excepciones**

- 2a. El estudiante cancela en la confirmación: no se registra nada.
- 3a. El usuario no es estudiante: «Solo los estudiantes pueden solicitar reservas.»
- 3b. El laboratorio no existe o está inactivo: «El laboratorio X no está disponible para reservas.»
- 3c. Bloque fuera de 07:00–22:00 o sin hora exacta: «El horario debe ser un bloque de una hora entre las 7:00 y las 22:00.»
- 3d. El horario ya pasó: «No puedes reservar un horario que ya pasó.»
- 4a. Ya hay una reserva aprobada en ese horario: «Ese horario ya fue aprobado para otra persona. Elige otro.»
- 4b. El estudiante ya tiene una solicitud o reserva en esa hora: «Ya tienes una solicitud o una reserva en ese horario.»

**Postcondición:** Existe una reserva en estado Pendiente, visible para el encargado del laboratorio y en «Mis reservas» del estudiante.

**Criterio de aceptación:** Sobre un horario libre y futuro, la solicitud queda registrada como Pendiente y asociada al estudiante y al laboratorio (RF-02); sobre un horario ya aprobado, pasado o duplicado, el sistema la rechaza con el mensaje correspondiente.

**Regla de negocio:** Varios estudiantes pueden tener solicitudes pendientes sobre el mismo horario; solo una puede aprobarse (índice único filtrado UX_Reserva_Aprobada).

---

## CU-03 · Cancelar reserva

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-03 · Cancelar reserva |
| Actor principal | Estudiante |
| Relaciones | — |
| Precondición | El estudiante inició sesión y tiene reservas Pendiente o Aprobada que aún no empezaron. |

**Flujo básico**

1. El estudiante selecciona una reserva en «Mis reservas» y pulsa «Cancelar reserva».
2. El sistema pide confirmación y el estudiante acepta.
3. El sistema verifica que la reserva es suya, está pendiente o aprobada y no ha empezado.
4. El sistema cambia el estado a Cancelada.
5. El sistema actualiza la lista; si estaba aprobada, el horario vuelve a figurar libre.

**Flujos alternativos y excepciones**

- 2a. El estudiante no confirma: no cambia nada.
- 3a. La reserva es de otra persona: «Solo puedes cancelar tus propias reservas.»
- 3b. Estado distinto de pendiente o aprobada: «Solo se pueden cancelar reservas pendientes o aprobadas.»
- 3c. Ya empezó o pasó: «No se puede cancelar una reserva que ya empezó o ya pasó.»
- 4a. El estado cambió entre la lectura y la actualización: «La reserva cambió de estado. Actualiza la lista e inténtalo de nuevo.»

**Postcondición:** La reserva queda Cancelada; no se borra, se conserva para el historial.

**Criterio de aceptación:** Una reserva propia, futura, pendiente o aprobada pasa a Cancelada y libera el horario; una ajena, ya iniciada o ya atendida es rechazada con mensaje.

---

## CU-04 · Aprobar o rechazar solicitud

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-04 · Aprobar o rechazar solicitud |
| Actor principal | Encargado de laboratorio (el Administrador puede atender cualquier laboratorio) |
| Relaciones | «include» CU-08 Notificar resultado · «extend» CU-09 Registrar motivo de rechazo |
| Precondición | El encargado o administrador inició sesión y existe al menos una solicitud Pendiente de un laboratorio a su cargo. |

**Flujo básico**

1. El sistema lista, en la pestaña «Solicitudes», las solicitudes pendientes de los laboratorios del encargado.
2. El encargado selecciona una y pulsa «Aprobar»; el sistema pide confirmación y el encargado acepta.
3. El sistema verifica permiso, que la solicitud siga pendiente, que el laboratorio sea del encargado y que el horario sea futuro.
4. En una sola transacción, el sistema marca la solicitud Aprobada (registra quién decidió y cuándo) y rechaza automáticamente las demás pendientes del mismo laboratorio, fecha y hora con el motivo «El horario fue asignado a otra solicitud.»
5. El sistema notifica el resultado al estudiante aprobado y a cada estudiante rechazado automáticamente (CU-08).
6. El sistema confirma al encargado que el horario quedó bloqueado y actualiza la lista.

**Flujos alternativos y excepciones**

- 2a. El encargado pulsa «Rechazar...»: el sistema pide el motivo (CU-09), pasa la solicitud a Rechazada, guarda el motivo y notifica (CU-08). El horario sigue libre.
- 3a. Rol sin permiso: «No tienes permiso para atender solicitudes.»
- 3b. La solicitud ya fue atendida: «La solicitud ya fue atendida.»
- 3c. Laboratorio de otro encargado: «Esa solicitud corresponde a un laboratorio de otro encargado.»
- 3d. El horario ya pasó: «Esa solicitud corresponde a un horario que ya pasó. Puedes rechazarla.»
- 4a. Ya existe una aprobada en ese horario: «Ya existe una reserva aprobada para ese laboratorio, fecha y hora.» No se cambia nada.
- 4b. Otro encargado la resolvió primero: «La solicitud ya no está pendiente. Actualiza la lista.»
- 5a. La notificación se envía después de confirmar la transacción: un fallo al notificar no deshace la decisión ya guardada.

**Postcondición:** La solicitud queda Aprobada (horario bloqueado) o Rechazada, y los estudiantes afectados fueron notificados.

**Criterio de aceptación:** Al aprobar, la solicitud pasa a Aprobada, las competidoras a Rechazada con el motivo automático y nadie más puede solicitar ese horario (RF-03); solo el encargado del laboratorio o un administrador pueden decidir, y una solicitud no se atiende dos veces.

---

## CU-05 · Gestionar laboratorios y equipos

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-05 · Gestionar laboratorios y equipos |
| Actor principal | Administrador |
| Relaciones | — |
| Precondición | El administrador inició sesión; para crear un laboratorio existe al menos un encargado activo. |

**Flujo básico**

1. El administrador abre la pestaña «Laboratorios» (o «Equipos»), que lista los registros activos e inactivos.
2. Pulsa «Nuevo» e ingresa código, nombre, ubicación, capacidad y encargado (para equipos: laboratorio, código y nombre).
3. El sistema valida los datos y registra el laboratorio o equipo.
4. El sistema actualiza la lista. También puede editar un laboratorio o activar/desactivar laboratorios y equipos; un laboratorio inactivo deja de ofrecerse para reservar.

**Flujos alternativos y excepciones**

- 3a. Campo obligatorio vacío o demasiado largo: «<campo> es obligatorio.» / «<campo> no puede pasar de N caracteres.»
- 3b. Capacidad no numérica o fuera de 1–255: «La capacidad debe ser un número entero.» / «La capacidad debe estar entre 1 y 255.»
- 3c. Sin encargado: «Elige un encargado para el laboratorio.»
- 3d. Código repetido: «Ya existe un laboratorio (o equipo) con el código X.»

**Postcondición:** El catálogo queda actualizado y se refleja de inmediato en la pantalla del estudiante.

**Criterio de aceptación:** Con datos válidos el laboratorio o equipo queda creado y aparece en la lista; con un dato inválido o un código repetido, el sistema lo rechaza con un mensaje claro y no guarda nada.

---

## CU-06 · Ver reporte de uso

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-06 · Ver reporte de uso |
| Actor principal | Administrador |
| Relaciones | — |
| Precondición | El administrador inició sesión. |

**Flujo básico**

1. El administrador abre la pestaña «Reportes» y elige fecha inicial y final.
2. El sistema valida el periodo.
3. El sistema muestra, por laboratorio, las reservas aprobadas y el porcentaje de ocupación = aprobadas ÷ (días × 15) × 100.
4. El sistema muestra también el uso por hora del día.

**Flujos alternativos y excepciones**

- 2a. Faltan fechas: «Elige las fechas del periodo.»
- 2b. Fin anterior al inicio: «La fecha final no puede ser anterior a la inicial.»
- 2c. Más de 366 días: «El periodo no puede pasar de un año.»

**Postcondición:** No cambia ningún dato.

**Criterio de aceptación:** Para un periodo válido, la ocupación de cada laboratorio es el porcentaje de bloques aprobados sobre los bloques disponibles del periodo (prueba automática); un periodo inválido es rechazado con mensaje.

---

## CU-07 · Validar disponibilidad

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-07 · Validar disponibilidad |
| Actor principal | Ninguno (lo ejecuta el sistema dentro de CU-02) |
| Relaciones | Incluido por CU-02 |
| Precondición | CU-02 llegó al paso de validación con laboratorio, fecha y bloque ya verificados. |

**Flujo básico**

1. El sistema consulta las horas aprobadas del laboratorio en la fecha.
2. El sistema comprueba que el bloque no esté aprobado y que el estudiante no tenga ya una solicitud o reserva en esa hora.
3. El sistema devuelve «disponible» y CU-02 continúa.

**Flujos alternativos y excepciones**

- 2a. Bloque aprobado: «Ese horario ya fue aprobado para otra persona. Elige otro.»
- 2b. Duplicado del mismo estudiante: «Ya tienes una solicitud o una reserva en ese horario.»

**Postcondición:** No cambia ningún dato.

**Criterio de aceptación:** Un horario ya aprobado, o ya solicitado por el mismo estudiante, nunca llega a registrarse como solicitud nueva.

---

## CU-08 · Notificar resultado

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-08 · Notificar resultado |
| Actor principal | Servicio de notificación (actor no humano) |
| Relaciones | Incluido por CU-04 |
| Precondición | El encargado acaba de aprobar o rechazar una solicitud (CU-04). |

**Flujo básico**

1. El sistema arma el mensaje: «Tu reserva de LAB el fecha a las hora fue aprobada.» o «Tu solicitud de LAB fue rechazada. Motivo: …».
2. El sistema entrega el mensaje al Notificador, una vez por cada estudiante afectado (incluidos los rechazados automáticamente).

**Flujos alternativos y excepciones**

- 2a. Notificación simulada: la implementación actual (NotificadorLog) escribe el mensaje en el registro de la aplicación; no envía correo real. La interfaz Notificador permite agregar el envío por SMTP sin tocar ReservaService.

**Postcondición:** El aviso queda registrado para cada estudiante afectado.

**Criterio de aceptación:** Cada decisión genera un mensaje con laboratorio, fecha, hora y resultado (y motivo si se rechazó) para cada estudiante afectado (prueba automática con un notificador de prueba).

---

## CU-09 · Registrar motivo de rechazo

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-09 · Registrar motivo de rechazo |
| Actor principal | Encargado de laboratorio |
| Relaciones | Extiende CU-04 (solo al rechazar) |
| Precondición | El encargado está rechazando una solicitud pendiente en CU-04. |

**Flujo básico**

1. El sistema abre un cuadro que pide el motivo.
2. El encargado escribe el motivo (máximo 200 caracteres) y acepta.
3. El sistema guarda el motivo con la solicitud; el estudiante lo ve en «Mis reservas».

**Flujos alternativos y excepciones**

- 2a. Motivo vacío: «Indica el motivo del rechazo.»
- 2b. Más de 200 caracteres: «El motivo no puede pasar de 200 caracteres.»
- 2c. El encargado cierra el cuadro sin aceptar: la solicitud sigue Pendiente.

**Postcondición:** La solicitud queda Rechazada con su motivo.

**Criterio de aceptación:** Un rechazo sin motivo, o con más de 200 caracteres, no se registra; con un motivo válido queda guardado y visible para el estudiante.

---

## CU-10 · Iniciar sesión

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-10 · Iniciar sesión |
| Actor principal | Estudiante, Encargado o Administrador |
| Relaciones | — |
| Precondición | La cuenta existe (creada por el administrador, CU-11). |

**Flujo básico**

1. El usuario ingresa correo y contraseña y pulsa «Ingresar».
2. El sistema busca la cuenta y compara la contraseña con su hash bcrypt.
3. Si coincide, reinicia a 0 el contador de intentos fallidos.
4. El sistema abre la pantalla según el rol: estudiante, encargado o administrador.

**Flujos alternativos y excepciones**

- 1a. Falta correo o contraseña: «Ingresa tu correo y tu contraseña.»
- 2a. Correo inexistente: «Correo o contraseña incorrectos.» (mismo mensaje que una clave errónea, para no revelar qué correos existen).
- 2b. Contraseña incorrecta con menos de 3 fallos: «Correo o contraseña incorrectos. Intentos restantes: N.»
- 2c. Tercer fallo consecutivo: la cuenta pasa a Bloqueada: «Contraseña incorrecta. Tu cuenta quedó bloqueada; contacta al administrador.»
- 2d. Cuenta desactivada: «Tu cuenta está desactivada. Contacta al administrador.»
- 2e. Cuenta bloqueada (aun con la clave correcta): «Tu cuenta está bloqueada por intentos fallidos. Contacta al administrador.»

**Postcondición:** Hay una sesión activa con el usuario y su rol.

**Criterio de aceptación:** Con credenciales correctas el usuario entra a la pantalla de su rol; con credenciales incorrectas no entra y recibe un mensaje (RF-01); al tercer fallo la cuenta queda bloqueada; las contraseñas se guardan cifradas con bcrypt (RNF-02).

---

## CU-11 · Gestionar usuarios

| Campo | Contenido |
|---|---|
| Identificador y nombre | CU-11 · Gestionar usuarios |
| Actor principal | Administrador |
| Relaciones | — |
| Precondición | El administrador inició sesión. |

**Flujo básico**

1. El administrador abre la pestaña «Usuarios», pulsa «Nuevo» e ingresa nombres, apellidos, correo, contraseña inicial y rol.
2. El sistema valida los datos y guarda la contraseña como hash bcrypt, nunca en texto plano.
3. El sistema crea la cuenta Activa y actualiza la lista.
4. Variantes: activar o desactivar una cuenta; desbloquear una cuenta bloqueada por intentos fallidos (vuelve a Activa con el contador en 0).

**Flujos alternativos y excepciones**

- 2a. Dato obligatorio vacío o demasiado largo: «<campo> es obligatorio.» / «<campo> no puede pasar de N caracteres.»
- 2b. Sin rol: «Elige un rol.»
- 2c. Estudiante con correo fuera de @uni.pe: «El correo de un estudiante debe terminar en @uni.pe (nombre@uni.pe).»
- 2d. Encargado o administrador fuera de @uni.edu.pe: «El correo de un encargado o administrador debe terminar en @uni.edu.pe (nombre@uni.edu.pe).»
- 2e. Contraseña de menos de 8 caracteres: «La contraseña debe tener al menos 8 caracteres.»
- 2f. Correo repetido: «Ya existe un usuario con el correo X.»
- V1. El administrador intenta desactivarse a sí mismo: «No puedes desactivar tu propia cuenta.»

**Postcondición:** La cuenta existe con el estado indicado.

**Criterio de aceptación:** Una cuenta con el dominio de correo correcto y una contraseña de al menos 8 caracteres queda creada con la clave cifrada; incumplir cualquier regla produce un mensaje y no crea nada; el administrador no puede desactivar su propia cuenta.

