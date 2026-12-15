# Clínica Huella

Aplicación de escritorio en **Java + JavaFX** para gestionar las mascotas de una clínica veterinaria y su historial de visitas.
Examen del módulo de Desarrollo de Interfaces (2º DAM).

Autor: **Jesús Pérez**

---

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 27 |
| Maven | 3.8 o superior (incluido `mvnw`) |
| JavaFX | 21 (lo descarga Maven) |
| Lombok | 1.18.48 (lo descarga Maven) |

No necesita base de datos ni conexión a Internet: los datos se guardan **en memoria** y se cargan con ejemplos al arrancar.

### Variables de entorno

No se necesita ninguna (no hay base de datos ni servicios externos).

---

## Cómo ejecutar

Desde la carpeta del proyecto:

```bash
mvn clean javafx:run
```

o con el wrapper incluido:

```bash
./mvnw clean javafx:run      # Linux / macOS / Git Bash
mvnw.cmd clean javafx:run    # Windows (cmd / PowerShell)
```

Para compilar sin ejecutar:

```bash
mvn clean compile
```

> Los datos se pierden al cerrar la aplicación; al volver a abrirla se cargan de nuevo los datos de ejemplo.

---

## Pantallas

Todas las vistas tienen la cabecera verde con el logo de **Clínica Huella** y el nombre **Jesús Pérez** al pie.

### 1. Ventana principal (`main-view.fxml`)

- **Buscar**: campo de texto que filtra la tabla al momento por parte del nombre.
- **Filtrar**: abre la ventana emergente *Elija especie* con un desplegable (se puede escribir una especie que no esté en la lista) y los botones Aceptar y Cancelar.
- **Quitar filtro**: sólo aparece cuando hay un filtro aplicado; vuelve a mostrar todas las especies.
- **Tabla de mascotas**: Nombre, Especie y Dueño. Con **doble clic** en una fila se abre su ficha.
- **Añadir**: abre el alta de mascota.
- **Eliminar**: pide confirmación (*¿Estás seguro de eliminar esta mascota?*, Sí / No) antes de borrar la mascota seleccionada.
- **Barra inferior**: número de mascotas de cada especie y total facturado por la clínica.

### 2. Alta de mascota (`altamascota-view.fxml`)

Formulario *Introduzca los datos* con Nombre, Especie (desplegable editable), Fecha de nacimiento, Dueño y Teléfono, y los botones Aceptar y Cancelar.

- Todos los campos son obligatorios.
- El teléfono sólo admite números (máximo 9 cifras).
- Si algún dato no es válido se muestra un aviso y no se guarda.

### 3. Ficha de mascota (`fichamascota-view.fxml`)

Dividida en dos mitades:

- **Datos**: nombre, especie, fecha de nacimiento, dueño, teléfono y total facturado.
- **Historial visitas**: tabla con Fecha, Motivo e Importe, y debajo el número de visitas y el coste total (en €).

Botones:

- **Registrar visita**: abre la ventana emergente *Añadir visita* con Fecha, Motivo (desplegable editable) e Importe (€). La visita aparece al momento en el historial y se actualizan los totales.
- **Volver**: regresa al listado.

---

## Historias de usuario

| Historia | Descripción |
|---|---|
| H1 Listado de mascotas | Al abrir la app se ve el listado con nombre, especie y dueño. |
| H2 Búsqueda | Búsqueda por parte del nombre y filtro por especie, al momento. |
| H3 Baja de mascota | Eliminar la mascota seleccionada pidiendo confirmación. |
| H4 Resumen | Número de mascotas por especie y total facturado, siempre visibles. |
| H5 Alta de mascota | Formulario con validación (obligatorios y teléfono numérico). |
| H6 Ficha de mascota | Datos, historial de visitas y total facturado de una mascota. |
| H7 Registrar visita | Añadir una visita desde la ficha y verla al momento. |
| H8 Ver totales | Número de visitas y coste total siempre actualizados. |

---

## Manual de estilo

- **Colores**: verde `#2E7D6B` (cabeceras y botones principales) y naranja `#F28C28` (acciones destacadas y elementos seleccionados), con blancos y grises para fondos y textos.
- **Tipografía**: títulos a 22pt en negrita, subtítulos a 16pt y texto a 14pt.
- **Logo**: *Clínica Huella* en la cabecera (64 px) y como icono de todas las ventanas.
- Los estilos están en `style.css`, enlazado desde cada vista con `styleClass`.

---

## Estructura del proyecto

```text
src/main
├── java
│   ├── module-info.java
│   └── com/cesur/appexamen
│       ├── Launcher.java                 Punto de entrada (main)
│       ├── App.java                      Arranca JavaFX, icono y primera vista
│       ├── common
│       │   ├── SceneNavigator.java       Navegación entre vistas e inyección de dependencias
│       │   └── AppContext.java           Datos compartidos (mascota seleccionada)
│       ├── controllers
│       │   ├── MainController.java
│       │   ├── AltaMascotaController.java
│       │   └── FichaMascotaController.java
│       ├── data
│       │   ├── DAO.java                  Interfaz genérica
│       │   ├── MascotaDAO.java           Operaciones propias de mascotas
│       │   └── MascotaMemoriaDAO.java    Implementación en memoria con datos de ejemplo
│       └── models
│           ├── Mascota.java
│           └── Visita.java
└── resources/com/cesur/appexamen
    ├── style.css
    ├── imagenes/logo.png
    └── views
        ├── main-view.fxml
        ├── altamascota-view.fxml
        └── fichamascota-view.fxml
```

### Arquitectura

Patrón **MVC**:

- **Vista** (FXML): sólo define la interfaz; los eventos se enlazan con `onAction="#metodo"`.
- **Controlador**: uno por vista; recibe el `MascotaDAO` por constructor mediante `setControllerFactory` en `SceneNavigator`.
- **DAO**: acceso a los datos en memoria (`MascotaMemoriaDAO`), sin lógica de interfaz.
- **Modelos**: `Mascota` y `Visita` con Lombok. Relación 1:N: una mascota tiene muchas visitas.
