# Diagramas del sistema

Carpeta de los diagramas UML (Entregable 4 de la Semana 15): los siete de la plantilla del documento más clases, dominio (E/R) y despliegue, que enumera la sección 2.4 de las especificaciones.

| Diagrama | Imagen | Fuente |
|---|---|---|
| Paquetes | `01_paquetes.png` | `01_paquetes.dot` (Graphviz) |
| Caso de uso de negocio | `02_casos_uso_negocio.png` | `dibujo.py` (matplotlib) |
| Caso de uso del sistema | `03_casos_uso_sistema.png` | `dibujo.py` |
| Secuencia (CU-02 y CU-04) | `04a_secuencia_solicitar.png`, `04b_secuencia_aprobar.png` | `04a_…mmd`, `04b_…mmd` (Mermaid) |
| Actividades | `05_actividades.png` | `dibujo.py` |
| Estados (reserva y cuenta) | `06a_estados_reserva.png`, `06b_estados_cuenta.png` | `06a_…dot`, `06b_…dot` |
| Componentes | `07_componentes.png` | `07_componentes.dot` |
| Clases (modelo; servicios y DAO) | `08a_clases_modelo.png`, `08b_clases_servicios.png` | `08a_…dot`, `08b_…dot` |
| Dominio (E/R) | `09_dominio_er.png` | `09_dominio_er.dot` |
| Despliegue | `10_despliegue.png` | `10_despliegue.dot` |
| Gantt | `08_gantt.png` | — |

## Archivo de Visual Paradigm (`ReservaLab.vpp`)

El archivo nativo `.vpp` solo puede crearlo Visual Paradigm. Para generarlo desde estas imágenes y fuentes:

1. Instalar **Visual Paradigm Community Edition** (gratuita, uso no comercial) e iniciar sesión con la clave de activación que envía el programa.
2. *File > New Project* y guardar como `ReservaLab.vpp`.
3. Crear cada diagrama con *Diagram > New* (Package Diagram, Use Case Diagram, Sequence Diagram, Activity Diagram, State Machine Diagram, Component Diagram, Class Diagram, Entity Relationship Diagram, Deployment Diagram) y dibujarlo copiando los nombres y las relaciones de las imágenes de esta carpeta.
   Atajos de Visual Paradigm: el diagrama de clases puede generarse con *Tools > Code > Instant Reverse…* (Java Source) apuntando a `src/main/java`, y el E/R con *Tools > DB > Reverse Database…* (SQL Server) o importando `sql/01`–`sql/03`; después se depura para que coincida con las imágenes.
4. Para el de negocio, usar *Business Use Case* (barra diagonal en el óvalo) y *Business Actor*.
5. Guardar (*File > Save Project*), copiar `ReservaLab.vpp` a esta carpeta (`docs/diagramas/`) y subirlo con un commit.
6. Opcional: exportar cada diagrama desde Visual Paradigm (*File > Export > Diagram as Image*) y reemplazar las imágenes del documento de sustentación por las exportadas.

Las fichas textuales de los casos de uso están en `docs/especificacion-casos-de-uso.md`.
