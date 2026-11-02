# Sistema de Reserva de Laboratorios y Equipos

Proyecto grupal del curso **Ingeniería de Software (CIB02)** · Facultad de Ingeniería Eléctrica y Electrónica · UNI.

## Problema

Los estudiantes no tienen una forma centralizada de saber qué laboratorios o equipos están libres, y coordinar una reserva depende de preguntar informalmente o de una hoja de cálculo desactualizada. El sistema permite consultar la disponibilidad, solicitar una reserva y que el encargado del laboratorio la apruebe o la rechace.

## Estado actual

Fase de documentación y modelo de datos. El código de la aplicación se incorporará en las siguientes semanas.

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
├── docs/
│   ├── backlog.md          Product backlog inicial
│   ├── requisitos.md       Requisitos funcionales y no funcionales
│   ├── trazabilidad.md     Matrices de trazabilidad
│   ├── casos-de-uso.md     Casos de uso y su especificación
│   ├── plan-de-fases.md    Plan de las cuatro fases (RUP)
│   └── img/
│       └── casos-de-uso.png
└── sql/                    Scripts de la base de datos, en orden numérico
```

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

## Documentación

- [Product backlog](docs/backlog.md)
- [Requisitos](docs/requisitos.md)
- [Trazabilidad](docs/trazabilidad.md)
- [Casos de uso](docs/casos-de-uso.md)
- [Plan de fases](docs/plan-de-fases.md)
