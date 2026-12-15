# PLANNING.md

## Dominio

Clínica veterinaria. Gestión de **mascotas** y de sus **visitas** (1:N: una mascota tiene muchas visitas y cada visita pertenece a una sola mascota). Datos **en memoria** con datos de ejemplo; sin BD ni ficheros.

Autor visible en todas las vistas (`*.fxml`, no en los diálogos): **Jesús Pérez**, como `Text` al final centrado (alineación y márgenes en el FXML).

Referencia de estructura: `InventarioAppG1` (la carpeta Ejercicios no contiene proyectos JavaFX).

## Estructura

```text
src/main/java
├── module-info.java
└── com.cesur.appexamen
    ├── Launcher                       (main → App)
    ├── App                            (extends Application; sustituye a HelloApplication)
    ├── common
    │   ├── SceneNavigator
    │   └── AppContext
    ├── controllers
    │   ├── MainController
    │   ├── AltaMascotaController
    │   └── FichaMascotaController
    ├── data
    │   ├── DAO<T>                     (interfaz genérica)
    │   ├── MascotaDAO                 (interfaz, extends DAO<Mascota>)
    │   └── MascotaMemoriaDAO          (implementación en memoria con datos de ejemplo)
    └── models
        ├── Mascota
        └── Visita
src/main/resources/com/cesur/appexamen
├── style.css                          (pendiente: se creará al trabajar los estilos)
└── views
    ├── main-view.fxml
    ├── altamascota-view.fxml
    └── fichamascota-view.fxml
```

Se eliminan `HelloController` y `hello-view.fxml`.

## Modelos (Lombok: `@Data @NoArgsConstructor @AllArgsConstructor @Builder`)

**Mascota**

| Atributo | Tipo |
|---|---|
| id | Long |
| nombre | String |
| especie | String |
| fechaNacimiento | Date |
| nombreDueno | String |
| telefonoDueno | Integer |
| visitas | List\<Visita\> (relación 1:N) |

Constante: `ESPECIES = List.of("Perro", "Gato", "Conejo", "Ave", "Otro")`.

`ultimaVisita` no se guarda como atributo: se calcula a partir de `visitas` para no manejar `null` en mascotas sin visitas.

**Visita**

| Atributo | Tipo |
|---|---|
| id | Long |
| fecha | Date |
| motivo | String |
| importe | Double |

Constante: `MOTIVOS = List.of("Vacunación", "Revisión", "Cirugía", "Otro")`.

## Métodos

| Clase | Método | Parámetros | Retorno | Propósito |
|---|---|---|---|---|
| Mascota | agregarVisita | Visita visita | void | Añade una visita al historial |
| Mascota | calcularTotalFacturado | — | Double | Suma de importes de sus visitas |

| Mascota | obtenerUltimaVisita | — | Optional\<Date\> | Fecha de la visita más reciente |
| DAO\<T\> | obtenerTodos | — | List\<T\> | Lista completa |
| DAO\<T\> | insertar | T elemento | void | Añade un elemento (asigna id) |
| DAO\<T\> | eliminar | T elemento | void | Elimina un elemento |
| MascotaDAO | buscar | String texto, String especie | List\<Mascota\> | Mascotas cuyo nombre contiene el texto y de esa especie (vacío = sin filtro) |
| MascotaDAO | contarPorEspecie | String especie | Long | Nº de mascotas de esa especie |
| MascotaDAO | calcularTotalFacturado | — | Double | Suma facturada por toda la clínica |
| MascotaDAO | registrarVisita | Mascota mascota, Visita visita | void | Asigna id a la visita y la añade al historial |
| MascotaMemoriaDAO | cargarDatosEjemplo | — | void (privado) | Rellena la lista inicial con mascotas y visitas |
| AppContext | getInstancia | — | AppContext | Singleton |
| AppContext | guardar | String clave, Object valor | void | Guarda un dato compartido (clave `MASCOTA_SELECCIONADA`) |
| AppContext | obtener | String clave | Optional\<Object\> | Recupera un dato compartido |
| SceneNavigator | inicializar | Stage escenario, MascotaDAO mascotaDAO | void | Guarda el Stage y las dependencias |
| SceneNavigator | navegarA | String vista | void | Carga el FXML con `setControllerFactory` y cambia la Scene |

## Vistas, `fx:id` y controladores

Todos los controles llevan mnemónico (`_Texto`) y `Tooltip`. Layouts relativos; de momento sin CSS, el aspecto se da desde el FXML. Las tablas usan genéricos `TableView<Clase>` y `TableColumn<Clase, Tipo>` con `setCellValueFactory` mediante lambda.

### main-view.fxml → `MainController(MascotaDAO mascotaDAO)`

`BorderPane`:
- **top**: `MenuBar` con menú `_App` (`menuItemSalir`) y menú `_Editar` (`menuItemAnadir`, `menuItemEliminar`).
- **center**: `VBox` con
  - `HBox` alineado a la derecha: etiqueta `_Buscar` + `campoBusqueda` (TextField, filtra al escribir), botón `_Filtrar`, botón `_Quitar filtro`.
  - `tablaMascotas`: `TableView<Mascota>` con `columnaNombre`, `columnaEspecie`, `columnaDueno` (`TableColumn<Mascota, String>`).
  - `HBox` centrado: botón `_Añadir`, botón `_Eliminar`.
  - `VBox` centrado con `etiquetaResumenEspecies` y `etiquetaTotalFacturado` (resumen, H4).
- **bottom**: `etiquetaAutor` ("Jesús Pérez").

| Método | Propósito |
|---|---|
| initialize | Configura las columnas y carga la tabla |
| filtrarPorEspecie(ActionEvent) | btnFiltrar: `Dialog` "Elija especie" con desplegable editable; al aceptar filtra y muestra btnQuitarFiltro |
| quitarFiltro(ActionEvent) | btnQuitarFiltro (sólo visible con filtro): quita el filtro y se oculta |
| actualizarListado() | Privado: recarga la tabla con el texto de búsqueda y la especie filtrada (listener del campo) |
| abrirAltaMascota(ActionEvent) | Navega a altamascota-view |
| eliminarMascota(ActionEvent) | Si hay selección, `Alert` ERROR "¿Estás seguro de eliminar esta mascota?" con botones Sí/No; si no, `Alert` WARNING |
| confirmarEliminacion(Mascota) | Privado: pide confirmación y elimina |
| avisarSinSeleccion() | Privado: avisa de que no hay mascota seleccionada |
| abrirFichaMascota(MouseEvent) | Doble clic en la fila → guarda la mascota en AppContext y navega a fichamascota-view |
| salirAplicacion(ActionEvent) | Cierra la aplicación |
| cargarMascotas(List\<Mascota\>) | Privado: refresca el `ObservableList` |
| actualizarResumen() | Privado: muestra nº de mascotas por especie y total facturado |

### altamascota-view.fxml → `AltaMascotaController(MascotaDAO mascotaDAO)`

`VBox`: `etiquetaTitulo` ("Introduzca los datos"), `GridPane` con `campoNombre`, `comboEspecie` (ComboBox\<String\>), `selectorFechaNacimiento` (DatePicker), `campoDueno`, `campoTelefono`; `HBox` con `botonAceptar`, `botonCancelar`; `etiquetaAutor`.

| Método | Propósito |
|---|---|
| initialize | Carga `Mascota.ESPECIES` en el combo |
| guardarMascota(ActionEvent) | Valida, inserta y vuelve a main-view |
| cancelarAlta(ActionEvent) | Vuelve a main-view sin guardar |
| hayCamposVacios() | Privado: valida campos obligatorios |
| esTelefonoValido() | Privado: comprueba que el teléfono sólo tiene números (máx. 9); si no, Alert al aceptar |
| mostrarAviso(String) | Privado: Alert WARNING con el mensaje |
| volverAlListado() | Privado: navega a main-view |
| crearMascota() | Privado: construye la Mascota con el builder (LocalDate → Date con `ZoneId.systemDefault()`) |

### fichamascota-view.fxml → `FichaMascotaController(MascotaDAO mascotaDAO)`

`BorderPane`:
- **center**: `SplitPane` dividido en dos:
  - Izquierda "Datos": `etiquetaNombre`, `etiquetaEspecie`, `etiquetaFechaNacimiento`, `etiquetaDueno`, `etiquetaTelefono`, `etiquetaFacturado`.
  - Derecha "Historial visitas": `tablaVisitas` (`TableView<Visita>`) con `columnaFecha` (`TableColumn<Visita, Date>`, formateada con `setCellFactory`), `columnaMotivo` (`TableColumn<Visita, String>`), `columnaImporte` (`TableColumn<Visita, Double>`, formato €); debajo `etiquetaNumeroVisitas` y `etiquetaCosteTotal`.
- **bottom**: `HBox` con `botonRegistrarVisita`, `botonVolver`; `etiquetaAutor`.

| Método | Propósito |
|---|---|
| initialize | Recupera la mascota de AppContext y muestra datos e historial |
| registrarVisita(ActionEvent) | btnRegistrarVisita: `Dialog` "Añadir visita" (Fecha, Motivo editable, Importe €); Aceptar no cierra si los datos no son válidos |
| volverAlListado(ActionEvent) | Vuelve a main-view |
| mostrarDatosMascota(Mascota) | Privado: rellena etiquetas y tabla |
| validarVisita() | Privado: campos obligatorios e importe numérico (admite coma), avisa con Alert |
| crearVisita() | Privado: construye la Visita (LocalDate → Date) |
| actualizarTotales(Mascota) | Privado: muestra nº de visitas y coste total con setText; se llama al abrir la ficha y tras registrar una visita |

## Navegación

- main-view → altamascota-view (Añadir) → main-view (Aceptar/Cancelar).
- main-view → fichamascota-view (doble clic en fila) → main-view (Volver).
- Filtrar (main) y Registrar visita (ficha) son **diálogos modales**, no vistas.

## Commits previstos

| Orden | Commit |
|---|---|
| 0 | `config: estructura base del proyecto (Java 27, Lombok, App, SceneNavigator, AppContext)` |
| 1 | `H1 Listado de mascotas` |
| 2 | `H2 Búsqueda` |
| 3 | `H3 Baja de mascota` |
| 4 | `H4 Resumen` |
| 5 | `H5 Alta de mascota` |
| 6 | `H6 Ficha de mascota` |
| 7 | `H7 Registrar visita` |
| 8 | `H8 Ver totales` |
| 9..N | Uno por historia de usuario |
| — | `style: aplicar manual de estilo` (cuando se reciba) |
| — | `docs: README` |

## Decisiones

- Abrir ficha con doble clic y botón Volver en la ficha: **confirmado**.
- Fechas: `Date` en los modelos (como el enunciado), con conversión `LocalDate` ↔ `Date` mediante `ZoneId.systemDefault()` en los `DatePicker`.
- H1: `DAO<T>` solo tiene `obtenerTodos()`; el resto de métodos se añaden en su historia. `MainController` recibe `DAO<Mascota>` hasta que haga falta `MascotaDAO`.
- Se ajustarán con las historias: `ultimaVisita`, Facturado/Coste Total, contenido de los menús, Buscar y Motivo.
- H5: todos los campos del alta son obligatorios (evita nulos); el teléfono se valida al pulsar Aceptar.
- H7: Motivo es un ComboBox con la constante `Visita.MOTIVOS`; el diálogo se construye en código (no es una vista FXML).

## Correcciones

- Wrappers sólo en atributos; locales, parámetros y retornos con primitivos.
- Datos de ejemplo con `new Mascota(...)`/`new Visita(...)`; ids con contadores; sumas y búsquedas con bucles `for`.
- Botones de las vistas en el FXML con `fx:id="btnXxx"` y su atributo `@FXML`. Filtrar y Añadir visita son `Dialog` (ventanas emergentes) con desplegable editable. Eliminar usa `Alert` con `ButtonType.YES`/`ButtonType.NO`.
- Desplegables editables (especie en alta y filtro, motivo en visita).
- Ficha: `GridPane` con dos columnas al 50 % (Datos / Historial visitas), sin `SplitPane`.
- Resumen de especies y total facturado en la barra inferior de main-view, encima de "Jesús Pérez".

## Manual de estilo

- `style.css` enlazado en cada vista con `stylesheets="@../style.css"`; colores y fuentes con `styleClass`, maquetación en el FXML.
- Verde `#2E7D6B`: cabecera, cabeceras de tabla, botones principales (`.button`). Naranja `#F28C28`: botones destacados (`.boton-destacado`: Añadir, Registrar visita), fila seleccionada y foco. Gris (`.boton-secundario`): Cancelar, Volver, Quitar filtro. Fondo `#F5F5F5`, texto `#333333`.
- Tipografía: `.titulo` 22pt negrita, `.subtitulo` 16pt, texto general 14pt (`.root`).
- Logo `imagenes/logo.png` (huella "Clínica Huella"): cabecera de todas las vistas (64 px) e icono del escenario. Los diálogos y alertas usan `SceneNavigator.prepararVentanaEmergente(...)` para heredar icono y estilos.
