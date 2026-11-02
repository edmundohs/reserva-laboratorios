# Plan de las cuatro fases

Cada fase termina en un hito con una evidencia concreta que permite decidir si el proyecto continúa. Las nueve disciplinas se practican en las cuatro fases; lo que cambia es el esfuerzo que recibe cada una.

## 1. Inicio · Hito LCO (objetivos del ciclo de vida)

**Objetivo:** establecer el caso de negocio y el alcance: ¿tiene sentido construir el sistema?

**Qué se logra**

- Identificar actores y casos de uso principales, sin detallarlos todos.
- Delimitar qué entra y qué queda explícitamente fuera.
- Listar riesgos críticos y esbozar una arquitectura candidata.

**Evidencia que cierra el hito**

- Diagrama de casos de uso con actores y frontera.
- Documento de alcance con la lista de "lo que NO hará" el sistema, aprobado por el docente y el encargado del laboratorio.
- Lista de riesgos críticos (por ejemplo, doble reserva simultánea y adopción por los encargados).

## 2. Elaboración · Hito LCA (arquitectura del ciclo de vida)

**Objetivo:** despejar el riesgo técnico con una arquitectura de referencia ejecutable.

**Qué se logra**

- Detallar los casos de uso críticos (CU-02 y CU-04).
- Construir el esqueleto que atraviesa de extremo a extremo: autenticarse, solicitar, aprobar y bloquear el horario.
- Mitigar el riesgo mayor (reservas simultáneas) y planificar la Construcción.

**Evidencia que cierra el hito**

- Esqueleto del sistema corriendo, con demostración del flujo CU-02 → CU-04 contra la base de datos.
- Prueba de concurrencia aprobada: dos solicitudes sobre el mismo horario no producen dos aprobaciones.
- Documento de arquitectura (vistas) y plan detallado de la Construcción.

## 3. Construcción · Hito IOC (capacidad operativa inicial)

**Objetivo:** completar el producto sobre la arquitectura ya validada, por incrementos ejecutables.

**Qué se logra**

- Implementar los casos de uso restantes por orden de prioridad del backlog (CU-01, CU-03, CU-05, CU-06, CU-08, CU-09).
- Integrar y probar de forma continua cada incremento.

**Evidencia que cierra el hito**

- Versión beta desplegada con todos los casos de uso priorizados como alta y media.
- Informe de pruebas (unitarias, integración y sistema) con los defectos gestionados.
- Prueba de carga que verifica el requisito de rendimiento (≤ 2 s con 100 usuarios concurrentes).
- Matriz de trazabilidad actualizada.

## 4. Transición · Hito PR (lanzamiento del producto)

**Objetivo:** entregar el sistema a usuarios reales y lograr que lo acepten y lo operen con autonomía.

**Qué se logra**

- Piloto con un grupo de estudiantes y un encargado; corregir los defectos que reporten.
- Cargar el catálogo real de laboratorios y equipos.
- Capacitar al encargado y al administrador.

**Evidencia que cierra el hito**

- Acta de aceptación firmada por el encargado o el docente.
- Catálogo real cargado y sistema en operación.
- Manual de usuario y registro de la capacitación realizada.

## Criterio de continuidad

Si al cierre de la Elaboración la arquitectura ejecutable no supera la prueba de concurrencia, el proyecto no debería pasar a la Construcción; se itera sobre la arquitectura hasta mitigar ese riesgo.
