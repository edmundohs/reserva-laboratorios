# Arquitectura web y stack tecnológico

## Diagrama de arquitectura

![Arquitectura web y flujo de la petición «Solicitar reserva»](img/arquitectura-web.png)

El servidor de aplicación se divide en cuatro capas con una sola responsabilidad cada una: **seguridad** (Spring Security), **controlador** (REST), **servicio** (reglas de negocio) y **acceso a datos** (DAO con JDBC). Una petición siempre las atraviesa en ese orden.

### Flujo de «Solicitar reserva» (CU-02 / RF-02)

| Paso | Quién | Qué ocurre |
|---|---|---|
| 1 | Navegador → Nginx | `POST /api/reservas` con laboratorio, fecha y hora en JSON, por HTTPS. |
| 2 | Nginx → aplicación | Nginx termina TLS y reenvía la petición. |
| 3 | Seguridad | Comprueba la sesión y el rol. Sin sesión válida responde 401. |
| 4 | Controlador | Valida el formato de los datos. Si es incorrecto responde 400. |
| 5 | Servicio | Comprueba fecha vigente, horario de 7:00 a 22:00 y horario libre (CU-07). Si está ocupado responde 409. |
| 6 | DAO → SQL Server | `INSERT` con `PreparedStatement`. El índice único filtrado es la última barrera contra el doble bloqueo. |
| 7 | SQL Server → DAO | Confirma y devuelve el identificador. |
| 8 | Capas → controlador | Responde `201 Created` con la reserva en estado «Pendiente». |
| 9 | Nginx → navegador | La vista marca el horario como pendiente. El correo se envía después, cuando el encargado decide (CU-04). |

## Stack tecnológico

| Pieza | Tecnología | Requisito que la justifica | Alternativas descartadas |
|---|---|---|---|
| Interfaz | HTML5, CSS3 y JavaScript sin framework | RNF-01: carga rápida sin descargar un framework. RF-02: formulario con validación nativa. | React, Angular: compilación y curva de aprendizaje para solo tres vistas. |
| Servidor web | Nginx | RNF-02: HTTPS para las credenciales. RNF-03: sirve la interfaz aunque la aplicación se reinicie. | Apache HTTPD: más configuración. Exponer la aplicación sin proxy: sin TLS en el borde. |
| Aplicación | Java 21 y Spring Boot 3 | Restricción del curso (JDK 21). RF-01 a RF-03 como endpoints REST. Mismo lenguaje que el cliente JavaFX final. | Node.js, PHP: otro lenguaje fuera del resto del proyecto. Jakarta EE puro: más configuración. |
| Seguridad | Spring Security, BCrypt, cookie HttpOnly | RNF-02: contraseñas con bcrypt. RF-01: autenticación. | JWT en el navegador: expuesto a XSS. MD5 o SHA-1 sin sal: no cumplen RNF-02. |
| Acceso a datos | JDBC, `PreparedStatement`, DAO, HikariCP | Restricción del curso. RNF-01: pool para 100 usuarios concurrentes. Evita inyección SQL. | JPA/Hibernate: oculta el SQL y queda fuera de lo pedido. |
| Base de datos | SQL Server (ReservaLab) | RF-03: índice único filtrado `UX_Reserva_Aprobada`. Scripts ya escritos en T-SQL; respaldo `.bak`. | MySQL, PostgreSQL: reescribir el modelo. SQLite: sin la concurrencia prevista. |
| Notificaciones | Spring Mail sobre SMTP institucional | CU-08: el estudiante recibe la decisión. | SMS, WhatsApp: costo y proveedor externo. |
| Caché | Ninguna por ahora | RNF-01: una consulta indexada responde en menos de 2 s con 100 usuarios. | Redis: componente extra sin necesidad medida. |
| Construcción y despliegue | Maven y JAR ejecutable con reinicio automático | RNF-03: la aplicación se levanta sola dentro del horario de 7:00 a 22:00. | Docker con Kubernetes: sobredimensionado para un servidor. |

## Prototipo

La vista «Disponibilidad de laboratorios» (CU-01 y el inicio de CU-02) está en [`web-prototipo/`](../web-prototipo/index.html). Se abre con doble clic en `index.html`; los datos son de ejemplo.
