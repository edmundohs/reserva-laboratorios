# Sistema de Reserva de Laboratorios y Equipos

Proyecto grupal del curso **Ingeniería de Software (CIB02)** · Facultad de Ingeniería Eléctrica y Electrónica · UNI.

## Problema

Los estudiantes no tienen una forma centralizada de saber qué laboratorios o equipos están libres, y coordinar una reserva depende de preguntar informalmente o de una hoja de cálculo desactualizada. El sistema permite consultar la disponibilidad, solicitar una reserva y que el encargado del laboratorio la apruebe o la rechace.

## Estado actual

Documentación y modelo de datos completos. **Aplicación de escritorio JavaFX funcionando** con inicio de sesión, consulta de disponibilidad, solicitud y cancelación de reservas, aprobación o rechazo con motivo, administración de laboratorios, equipos y usuarios, y reporte de uso.

## Integrantes

| Integrante | Aporte inicial al repositorio |
|---|---|
| Edmundo Mauro Huicho Saccsara | Configuración del repositorio: `.gitignore` y README |
| Frank Alejandro Flores Gonzales | Backlog, requisitos y trazabilidad |
| Jose Richard Quicaña Arbieto | Casos de uso y plan de fases |
| Hugo Aron Velásquez Pérez | Modelo de datos (scripts SQL) |

## Estructura del repositorio

```
reserva-laboratorios/
├── README.md
├── .gitignore
├── pom.xml                 Configuración Maven
├── db.properties.example   Plantilla de conexión (la real no se versiona)
├── scripts/                iniciar.bat: abre el .jar en Windows
├── src/                    Código de la aplicación (main y test)
├── web-prototipo/          Prototipo HTML/CSS/JS de la Tarea 12 (exploración, no es la aplicación final)
├── db-backup/              Respaldo .bak de la base ReservaLab
├── docs/
│   ├── backlog.md          Product backlog inicial
│   ├── requisitos.md       Requisitos funcionales y no funcionales
│   ├── trazabilidad.md     Matrices de trazabilidad
│   ├── casos-de-uso.md     Casos de uso y su especificación
│   ├── especificacion-casos-de-uso.md  Fichas textuales de los 11 casos de uso
│   ├── diagramas/          Los 7 diagramas UML (imágenes y fuentes) y el .vpp de Visual Paradigm
│   ├── instalacion-en-otra-pc.md  Empaquetado .jar e instalación en otro equipo
│   ├── Grupo3_..._ProyectoSoftware.docx / .pdf  Documento de sustentación
│   ├── plan-de-fases.md    Plan de las cuatro fases (RUP)
│   ├── arquitectura-y-stack.md  Arquitectura web explorada en la Tarea 12
│   └── img/
└── sql/                    Scripts de la base de datos, en orden numérico
```

## Requisitos previos

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | 21 (LTS) | Compilar y ejecutar |
| IntelliJ IDEA | 2025.3 (Community o Ultimate) | IDE del equipo |
| Maven | 3.9 o superior (incluido en IntelliJ) | Construcción y dependencias |
| SQL Server | 2019 o superior (Express sirve) | Base de datos `ReservaLab` |
| SSMS | cualquier versión reciente | Ejecutar los scripts SQL |
| Git | cualquier versión reciente | Control de versiones |

## Cómo compilar y ejecutar

1. **Clonar** el repositorio y abrirlo en IntelliJ (*File > Open* y elegir la carpeta que contiene `pom.xml`; confiar en el proyecto).
   ```bash
   git clone https://github.com/edmundohs/reserva-laboratorios.git
   cd reserva-laboratorios
   ```
2. **Configurar el JDK 21** en IntelliJ: *File > Project Structure > Project > SDK = 21*. Esperar a que Maven descargue las dependencias (JavaFX 21, mssql-jdbc).
3. **Crear la base de datos**: ejecutar en SSMS los scripts de `sql/` en orden (`00` a `05`, ver sección *Base de datos*). El script `04` crea los usuarios y laboratorios de demostración.
4. **Crear la configuración local**: copiar `db.properties.example` como `db.properties` en la raíz y escribir la cadena de conexión, el usuario y la clave de SQL Server. Este archivo está en `.gitignore` y **no se sube**.
5. **Compilar** (desde la terminal de IntelliJ o desde el panel Maven):
   ```bash
   mvn clean compile
   ```
   Resultado esperado: `BUILD SUCCESS`.
6. **Ejecutar las pruebas**:
   ```bash
   mvn test
   ```
7. **Ejecutar la aplicación**:
   ```bash
   mvn javafx:run
   ```
   Se abre la pantalla de inicio de sesión. Entra con alguno de los [usuarios de demostración](#usuarios-de-demostración). Si `db.properties` falta o la base no está disponible, la pantalla de inicio de sesión muestra el error en lugar de cerrarse.

### Problemas frecuentes

| Síntoma | Causa probable | Solución |
|---|---|---|
| `release version 21 not supported` | IntelliJ o Maven usan otro JDK | Poner JDK 21 en *Project Structure* y en *Settings > Build Tools > Maven > Runtime* |
| `No se encontró el archivo db.properties` | Falta el archivo local | Copiar `db.properties.example` como `db.properties` |
| `Login failed for user` | Usuario o clave incorrectos, o autenticación SQL desactivada | Revisar `db.properties` y habilitar el modo mixto en SQL Server |
| `TCP/IP connection failed` | SQL Server no escucha en el puerto 1433 | Habilitar TCP/IP en *SQL Server Configuration Manager* y reiniciar el servicio |
| `mvn` no se reconoce (PowerShell) | Maven no está instalado en el PATH de Windows | Usar el panel **Maven** de IntelliJ (*Lifecycle > clean, compile, test*), o instalar Maven 3.9 y agregar su carpeta `bin` al PATH |

## Usuarios de demostración

El script `sql/04_datos_demo.sql` crea estos usuarios. **Todos usan la contraseña `Demo12345`** (en la base se guarda cifrada con bcrypt).

| Correo | Rol | Qué puede hacer |
|---|---|---|
| `estudiante.demo@uni.pe` | Estudiante | Consultar disponibilidad, solicitar y cancelar reservas |
| `estudiante2.demo@uni.pe` | Estudiante | Igual; sirve para probar dos solicitudes sobre el mismo horario |
| `encargado.demo@uni.edu.pe` | Encargado | Aprobar o rechazar solicitudes de sus laboratorios (LAB-01, LAB-02, LAB-03) |
| `admin.demo@uni.edu.pe` | Administrador | Todo lo anterior, más gestión de laboratorios, equipos y usuarios, y el reporte de uso |

### Recorrido de prueba

1. Entrar como `estudiante.demo@uni.pe`, elegir *LAB-01* y una fecha, seleccionar un horario libre y pulsar **Solicitar reserva**. Queda *Pendiente* en la pestaña *Mis reservas*.
2. Cerrar sesión y entrar como `estudiante2.demo@uni.pe`; pedir el **mismo** horario. Se permite porque todavía nadie lo tiene aprobado.
3. Cerrar sesión y entrar como `encargado.demo@uni.edu.pe`. En *Solicitudes pendientes* aparecen las dos. **Aprobar** una: el horario queda bloqueado y la otra solicitud se rechaza sola con el motivo «El horario fue asignado a otra solicitud.».
4. Para probar el rechazo manual, pedir otro horario y usar **Rechazar...**; el motivo es obligatorio y el estudiante lo ve en *Mis reservas*.
5. Entrar como `admin.demo@uni.edu.pe` para crear laboratorios, equipos y usuarios, y generar el reporte de uso.
6. Probar el bloqueo: fallar tres veces la contraseña de un usuario. La cuenta se bloquea y el administrador la libera en la pestaña *Usuarios*.

### Reglas del sistema

- Horarios de **una hora**, entre las 7:00 y las 22:00. No se reserva un horario que ya pasó.
- Una solicitud nueva queda **Pendiente**. Al aprobarla se bloquea el horario; ninguna otra persona puede reservarlo.
- Un estudiante no puede tener dos solicitudes o reservas en el mismo horario.
- Solo se cancelan reservas pendientes o aprobadas que todavía no empezaron.
- Cada encargado solo atiende los laboratorios que tiene a cargo; el administrador atiende todos.
- Tres contraseñas incorrectas seguidas bloquean la cuenta.
- Las contraseñas se guardan con **bcrypt**; el correo debe ser institucional (estudiantes `@uni.pe`; encargados y administradores `@uni.edu.pe`) y la contraseña tener al menos 8 caracteres.

### Pruebas automáticas

`mvn test` ejecuta las pruebas de las reglas de negocio (inicio de sesión y bloqueo, solicitud, cancelación, aprobación con rechazo automático de competidoras, rechazo con motivo, validaciones de laboratorios y usuarios, cálculo de ocupación del reporte) usando DAO en memoria, sin necesitar la base de datos.

## Arquitectura (MVC)

```
src/main/java/com/uni/reservalab/
├── App.java            Punto de entrada JavaFX
├── model/              Modelo: registros del dominio (Usuario, Laboratorio, Reserva...) y enumeraciones
├── dao/                Acceso a datos: Conexion (JDBC) y DAO con PreparedStatement
├── service/            Reglas de negocio (AuthService, ReservaService, CatalogoService...)
├── session/            Usuario con sesión iniciada
├── ui/                 Utilidades de pantalla: navegación, mensajes, formato de tablas
└── controller/         Controladores de las vistas (JavaFX)
src/main/resources/com/uni/reservalab/
└── view/               Vistas FXML y hoja de estilos app.css
```

## Prototipo web y arquitectura

La carpeta `web-prototipo` contiene el prototipo de la vista de disponibilidad (HTML, CSS y JavaScript). Se abre con doble clic en `index.html`; los datos son de ejemplo.

La arquitectura web y la definición del stack están en [docs/arquitectura-y-stack.md](docs/arquitectura-y-stack.md). Corresponden a la exploración de la Tarea 12; la aplicación que se entrega es la de escritorio JavaFX descrita arriba.


## Flujo de ramas

Trabajamos con ramas de vida corta y solicitudes de fusión (*pull requests*).

### Ramas

| Rama | Uso |
|---|---|
| `main` | Siempre estable. Solo recibe cambios mediante solicitudes de fusión. |
| `feature/<tema>` | Funcionalidad nueva, sea código o base de datos. |
| `docs/<tema>` | Documentación. |
| `fix/<tema>` | Corrección de errores. |

Cada rama sale de `main` actualizada, se fusiona y se borra.

> **Excepción:** la configuración inicial del repositorio (`.gitignore` y este README) se subió directamente a `main` por el dueño del repositorio, porque todavía no existía una base sobre la cual abrir una solicitud de fusión.

### Reglas acordadas

1. Nadie hace *push* directo a `main` (salvo la excepción anterior).
2. **Commits atómicos:** un solo cambio lógico por commit.
3. **Mensajes con prefijo:** `tipo: descripción corta`. Tipos: `feat`, `fix`, `docs`, `chore`, `refactor`, `test`.
4. Toda solicitud de fusión necesita la **aprobación de al menos un integrante distinto del autor**. Nadie aprueba su propia solicitud.
5. Se fusiona con **Create a merge commit**, no con *squash*, para conservar cada commit atómico en el historial.
6. Al fusionar se borra la rama.

### Ciclo de trabajo

```bash
git switch main
git pull
git switch -c docs/nombre-del-tema

# ...hacer un cambio...
git add archivo-modificado
git commit -m "docs: descripcion del cambio"

git push -u origin docs/nombre-del-tema
# abrir la solicitud de fusión en GitHub y pedir revisión a un compañero
```

### Lista de revisión de una solicitud de fusión

- [ ] El título y la descripción explican qué cambia y por qué.
- [ ] Cada commit hace un solo cambio y su mensaje lo describe.
- [ ] No hay archivos del IDE, compilados ni credenciales.
- [ ] Los documentos se ven bien en GitHub (formato, tablas, imágenes).
- [ ] Los scripts SQL corren en orden sobre una base limpia (si aplica).

### Ejemplos de mensajes de commit

```
docs: agrega product backlog inicial con ocho historias de usuario
feat: crea tablas Equipo y Reserva
fix: corrige el tipo de dato de la hora de inicio
chore: agrega .gitignore para Java, IntelliJ y sistema operativo
```

## Base de datos

Los scripts de `sql/` se ejecutan **en orden numérico** en SQL Server (por ejemplo, desde SSMS):

1. `00_crear_base_de_datos.sql`
2. `01_tablas_usuario_laboratorio.sql`
3. `02_tablas_equipo_reserva.sql`
4. `03_indice_reserva_aprobada.sql`
5. `04_datos_demo.sql` (datos de prueba; se puede ejecutar varias veces)

## Backup de la base de datos

La carpeta `db-backup/` contiene el respaldo completo de la base `ReservaLab` en formato `.bak` de SQL Server: `db-backup/ReservaLab.bak`. Incluye las tablas, el índice único de reservas aprobadas y los datos de demostración (usuarios, laboratorios y equipos).

Sirve para recuperar la base sin ejecutar los scripts de `sql/`, por ejemplo al instalar el sistema en otra computadora.

### Restaurar el backup

1. Copiar `db-backup/ReservaLab.bak` a una carpeta que el servicio de SQL Server pueda leer, por ejemplo `C:\Users\Public\` (si se restaura desde una carpeta personal, SQL Server puede responder *Access denied*).
2. Abrir SSMS, conectarse a la instancia y abrir una consulta nueva.
3. Ver los nombres lógicos de los archivos del backup:
   ```sql
   RESTORE FILELISTONLY FROM DISK = 'C:\Users\Public\ReservaLab.bak';
   ```
4. Restaurar la base. Si ya existe una base `ReservaLab`, se reemplaza:
   ```sql
   RESTORE DATABASE ReservaLab
   FROM DISK = 'C:\Users\Public\ReservaLab.bak'
   WITH REPLACE, RECOVERY, STATS = 10;
   ```
   Si el paso anterior falla porque las rutas de los archivos no existen en esa computadora, agregar un `MOVE` por cada archivo, con los nombres lógicos del paso 3:
   ```sql
   RESTORE DATABASE ReservaLab
   FROM DISK = 'C:\Users\Public\ReservaLab.bak'
   WITH MOVE 'NOMBRE_LOGICO_DATOS' TO 'C:\Datos\ReservaLab.mdf',
        MOVE 'NOMBRE_LOGICO_LOG'   TO 'C:\Datos\ReservaLab_log.ldf',
        REPLACE, RECOVERY, STATS = 10;
   ```
5. Crear el usuario de la aplicación si no existe (`reservalab_app`) y dar acceso a la base, y configurar `db.properties` como se explica en *Cómo compilar y ejecutar*.
6. Verificar: `SELECT COUNT(*) FROM Usuario;` debe devolver los usuarios de demostración, y la aplicación debe permitir iniciar sesión con ellos.

### Generar un backup nuevo

```sql
BACKUP DATABASE ReservaLab
TO DISK = 'C:\Users\Public\ReservaLab.bak'
WITH INIT, FORMAT, NAME = 'ReservaLab completo', STATS = 10;
```

Después copiar `C:\Users\Public\ReservaLab.bak` a `db-backup/` y subirlo con un commit. SQL Server no puede escribir directamente en carpetas personales como *Documentos*, por eso se genera en `C:\Users\Public\` (existe en todo Windows) y se copia.

## Empaquetado (.jar) e instalación en otra PC

El `pom.xml` genera un `.jar` ejecutable con todas las dependencias (`maven-shade-plugin`; clase principal `Launcher`).

1. En IntelliJ: panel *Maven* → *Lifecycle* → `clean` y luego `package` (o `mvn clean package`). Resultado: `target/reserva-laboratorios-0.1.0.jar`.
2. En la otra PC hacen falta **JDK 21** y **SQL Server**. Restaurar `db-backup/ReservaLab.bak` (ver *Backup de la base de datos*) y ejecutar `sql/05_usuario_aplicacion.sql` para crear el inicio de sesión `reservalab_app`.
3. Poner en una misma carpeta el `.jar`, `scripts/iniciar.bat` y un `db.properties` (copia de `db.properties.example`) con los datos de esa PC.
4. Doble clic en `iniciar.bat` o `java -jar reserva-laboratorios-0.1.0.jar`.

La guía completa, con la prueba de aceptación y los problemas frecuentes, está en [docs/instalacion-en-otra-pc.md](docs/instalacion-en-otra-pc.md). El `.jar` no se versiona (`.gitignore`).

## Documentación

- [Product backlog](docs/backlog.md)
- [Requisitos](docs/requisitos.md)
- [Trazabilidad](docs/trazabilidad.md)
- [Casos de uso](docs/casos-de-uso.md)
- [Especificación textual de los casos de uso](docs/especificacion-casos-de-uso.md)
- [Diagramas UML](docs/diagramas/LEEME.md)
- [Instalación en otra PC](docs/instalacion-en-otra-pc.md)
- [Plan de fases](docs/plan-de-fases.md)
- [Arquitectura web y stack](docs/arquitectura-y-stack.md)
