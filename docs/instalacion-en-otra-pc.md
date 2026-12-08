# Empaquetado (.jar) e instalación en otra PC

Esta guía cubre el punto 8.6 de la sustentación: generar el `.jar` ejecutable e instalarlo en una computadora distinta a la de desarrollo.

## 1. Generar el .jar (en la PC de desarrollo)

El `pom.xml` incluye `maven-shade-plugin`, que junta el código, JavaFX, el driver de SQL Server y jBCrypt en **un solo archivo**. La clase principal del `.jar` es `Launcher` (no `App`) para que JavaFX arranque correctamente desde el classpath.

**Desde IntelliJ:** panel *Maven* → *reserva-laboratorios* → *Lifecycle* → doble clic en `clean` y luego en `package`.
**Desde terminal** (si Maven está instalado): `mvn clean package`.

`package` también ejecuta las pruebas; si alguna falla, el `.jar` no se genera. Resultado: `target/reserva-laboratorios-0.1.0.jar`.

> El `.jar` incluye las librerías nativas de JavaFX **de la plataforma donde se construyó**. Si se construye en Windows, solo corre en Windows (suficiente para este proyecto). `.gitignore` excluye `*.jar`, por eso el archivo se entrega aparte del repositorio.

## 2. Armar la carpeta de instalación

Crear una carpeta `ReservaLab` con estos cuatro archivos y copiarla a la otra PC (USB o descarga):

| Archivo | De dónde sale |
|---|---|
| `reserva-laboratorios-0.1.0.jar` | `target/` |
| `iniciar.bat` | `scripts/iniciar.bat` del repositorio |
| `db.properties` | copia de `db.properties.example`, con los datos de **la otra PC** (paso 5) |
| `ReservaLab.bak` | `db-backup/ReservaLab.bak` del repositorio |

## 3. Requisitos en la otra PC

| Software | Versión | Comprobación |
|---|---|---|
| JDK | 21 (por ejemplo Eclipse Temurin 21) | `java -version` muestra `21.x` |
| SQL Server | 2019 o superior (Express sirve) | aparece el servicio *SQL Server (...)* en `services.msc` |
| SSMS | cualquier versión reciente | solo para restaurar la base |

No hacen falta Maven, IntelliJ ni Git: el `.jar` ya trae todo lo demás.

## 4. Restaurar la base de datos

1. Copiar `ReservaLab.bak` a una carpeta en la que SQL Server pueda leer, por ejemplo `C:\Users\Public\`. Las carpetas personales (Documentos, Escritorio) dan *Access denied*.
2. Abrir SSMS, conectarse a la instancia y ejecutar:
   ```sql
   RESTORE FILELISTONLY FROM DISK = 'C:\Users\Public\ReservaLab.bak';
   RESTORE DATABASE ReservaLab FROM DISK = 'C:\Users\Public\ReservaLab.bak'
       WITH REPLACE, RECOVERY, STATS = 10;
   ```
   Si la instalación guarda sus datos en otra ruta, usar `WITH MOVE` con los nombres lógicos que mostró `FILELISTONLY` (ver README, sección *Backup de la base de datos*).
3. Comprobar: `SELECT COUNT(*) FROM ReservaLab.dbo.Usuario;` (debe dar 4 o más).
4. Abrir `sql/05_usuario_aplicacion.sql`, cambiar la clave y ejecutarlo. Crea el inicio de sesión `reservalab_app` y reenlaza el usuario de la base restaurada.

**Alternativa sin backup:** crear la base ejecutando en orden `sql/00` a `sql/04` y luego `sql/05`.

## 5. Configurar la conexión

Crear `db.properties` junto al `.jar` (el archivo se lee de la carpeta desde donde se abre el programa):

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=ReservaLab;encrypt=true;trustServerCertificate=true
db.user=reservalab_app
db.password=la_clave_que_pusiste_en_el_paso_4
```

- Si SQL Server es una **instancia con nombre** (por ejemplo `PC\SQLEXPRESS`), usar `jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;databaseName=ReservaLab;...`.
- Si la conexión es por TCP y falla, abrir *SQL Server Configuration Manager* → *Protocolos de SQL Server* → habilitar **TCP/IP** y reiniciar el servicio.
- Para usar otro archivo de configuración: `java -Dreservalab.config=C:\ruta\db.properties -jar reserva-laboratorios-0.1.0.jar`.

## 6. Ejecutar y comprobar

Doble clic en `iniciar.bat` (o `java -jar reserva-laboratorios-0.1.0.jar` en una consola dentro de la carpeta). Debe aparecer la pantalla de inicio de sesión.

Prueba de aceptación en la otra PC:

1. Entrar con `estudiante.demo@uni.pe` / `Demo12345`.
2. En *Disponibilidad y reserva*, elegir LAB-01, una fecha futura y un horario libre → **Solicitar reserva**. Debe quedar *Pendiente* en *Mis reservas*.
3. Cerrar sesión y entrar con `encargado.demo@uni.edu.pe` / `Demo12345`; en *Solicitudes* aprobar la solicitud.
4. Volver al estudiante y comprobar que la reserva figura *Aprobada*.

## 7. Problemas frecuentes

| Síntoma | Causa probable | Solución |
|---|---|---|
| No se encontró el archivo `db.properties` | El archivo no está en la carpeta desde la que se abre el programa | Ponerlo junto al `.jar` y abrir con `iniciar.bat` |
| `Login failed for user 'reservalab_app'` | No se ejecutó `05_usuario_aplicacion.sql` o la clave no coincide | Ejecutarlo y repetir la misma clave en `db.properties` |
| `The TCP/IP connection to the host ... has failed` | TCP/IP deshabilitado o instancia con nombre | Ver paso 5 |
| `Error: JavaFX runtime components are missing` | Se está abriendo una clase distinta de `Launcher` o un `.jar` no empaquetado con shade | Usar el `.jar` de `target/` generado con `package` |
| `Cannot open backup device ... Access denied` | El `.bak` está en una carpeta personal | Copiarlo a `C:\Users\Public\` |
| `java` no se reconoce | JDK 21 no instalado o fuera del `PATH` | Instalar JDK 21 y abrir una consola nueva |
