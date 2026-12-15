# AGENTS.md

## Objetivo del proyecto

Aplicación de escritorio en Java con **JavaFX** (módulo de Desarrollo de Interfaces, 2º DAM). Cada práctica define su dominio, sus pantallas y sus historias de usuario en la sección *Especificación del ejercicio*. La aplicación sigue el patrón **MVC** con vistas en **FXML**, controladores por vista y modelos del dominio, y puede apoyarse en una capa de datos (JDBC/MySQL) o de servicios externos cuando la práctica lo requiera.

### Instrucciones generales

- Los métodos, vistas (`*.fxml`) y `fx:id` deben llamarse como indique la historia.
- Sólo se entregan los recursos que indique la práctica (enunciado, esquema SQL, imágenes, ficheros de datos...). Todo lo demás debe hacerlo el alumno.
- Si hay base de datos: credenciales por variables de entorno `DB_USER` y `DB_PASSWORD`.
- Si hay servicios externos (API de IA, etc.): claves por variables de entorno (por ejemplo `APIKEY`). Nunca en el código.
- Docker: comprobar antes; **no crear contenedor sin confirmación**. Si se crea, no usar `root`; crear usuario de app.
- `README.md` detallado (requisitos, variables de entorno, cómo ejecutar con `mvn clean javafx:run`, capturas o descripción de pantallas).
- Si falta estructura: preguntar; si no se da, proponerla en `PLANNING.md`.
- Si faltan métodos/firmas/vistas: preguntar y registrarlos en `PLANNING.md` antes de implementar.

### Flujo de trabajo y commits

- El usuario pide una historia; el agente implementa **sólo esa**, la prueba (compilación con `mvn clean compile` y pasos de comprobación manual en la interfaz) y da el **mensaje de commit exacto**. El usuario commitea y avisa para continuar.
- El agente **nunca** implementa historias que no se le hayan pedido ni avanza por su cuenta.
- Commits en el momento correcto, nunca al final. Puede haber commits extra (config/fix/docs/style).
- `PLANNING.md`: orden, vistas, controladores, métodos/firmas y commit previsto por historia.
- No mezclar historias en un commit.

### Tokens

- Responder solo lo justo y necesario. No hablar de más.
- Sin repetir código ni resumir lo ya hecho.
- Leer solo archivos necesarios. Sin alternativas largas no pedidas.

### Especificación del ejercicio (rellenar por práctica)

- **Dominio**: (descripción breve)
- **Pantallas/Vistas** (`*.fxml`) y su controlador:
- **Navegación** entre vistas:
- **Modelos/campos**:
- **Persistencia/servicios** (BD, fichero, API externa o ninguno):
- **Métodos requeridos** (si no se dan, proponer en `PLANNING.md` con firma y propósito):

| Clase | Método | Parámetros | Retorno | Propósito |
|---|---|---|---|---|
|  |  |  |  |  |

### Historias de Usuario

Se implementan de una en una, a petición del usuario. El agente pregunta cuál toca, la implementa, la prueba y propone el commit.

### Anexos (rellenar por práctica)

- **Anexo A**: esquema de la base de datos (`init.sql`), si aplica.
- **Anexo B**: datos iniciales (`data.sql` o fichero de datos), si aplica.
- **Anexo C**: bocetos o capturas de las pantallas, si se entregan.

---

# Tecnología

- Java 27
- Maven (con `mvnw`)
- JavaFX 21 (`javafx-controls`, `javafx-fxml`; `javafx-web` / `javafx-media` sólo si la práctica lo pide)
- `javafx-maven-plugin` (`mvn clean javafx:run`)
- FXML + Scene Builder
- CSS de JavaFX
- Lombok
- MySQL + JDBC (`mysql-connector-j`, `DataSource`) si hay persistencia
- LangChain4j (`langchain4j-open-ai`) si hay integración con IA
- `module-info.java` con `requires` y `opens ... to javafx.fxml` para cada paquete con controladores o modelos usados desde FXML

---

# Principios generales

## Legibilidad antes que complejidad

Se priorizarán soluciones simples y fáciles de entender.

No introducir patrones de diseño avanzados si no aportan un beneficio claro al ejercicio.

Todo desarrollador de nivel principiante/intermedio debe ser capaz de comprender el código sin dificultad.

## Programación orientada a objetos

Toda la lógica debe modelarse mediante objetos.

Evitar clases utilitarias gigantes con métodos estáticos para todo. Se admiten únicamente `SceneNavigator` (navegación) y `AppContext` (datos compartidos), tal como en los proyectos de referencia.

Cada clase debe representar una responsabilidad concreta.

## Uso de tipos objeto

Utilizar wrappers en lugar de tipos primitivos cuando representen atributos del dominio. *Importante, sólo para atributos*

### Correcto

```java
private Long id;
private String nombre;
private Boolean disponible;
```

### Evitar

```java
private long id;
private boolean disponible;
```

## Nombres en español

Todos los identificadores deben escribirse en español (clases del dominio, métodos, variables, `fx:id`, métodos `onAction`, clases CSS).

## Métodos pequeños y descriptivos

Cada método debe realizar una única tarea.

## Evitar flujos abruptos

No utilizar `break`, `continue` ni `return;` para controlar el flujo de ejecución.

Utilizar variables booleanas descriptivas cuando sea necesario.

Se permite `return valor;` cuando el método deba devolver un resultado.

---

# Documentación

## Comentarios

No utilizar comentarios tradicionales (`//` o `/* */`) en Java, ni `<!-- -->` en FXML.

## JavaDoc

Toda clase pública y método público deberá incluir JavaDoc descriptivo. Los atributos `@FXML` y los métodos manejadores de eventos también se documentan.

```java
/**
 * Guarda los datos introducidos en el formulario y vuelve a la vista principal.
 *
 * @param evento evento generado al pulsar el botón guardar.
 */
```

---

# Lombok

Utilizar Lombok para reducir código repetitivo en modelos y capas de datos.

Preferiblemente:

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@RequiredArgsConstructor
```

`module-info.java` debe incluir `requires static lombok;`.

---

# Principios SOLID

## S - Single Responsibility Principle

Cada clase debe tener una única responsabilidad. Un controlador por vista; el controlador no contiene SQL ni lógica de negocio.

## O - Open Closed Principle

Las funcionalidades deben poder ampliarse sin modificar innecesariamente el código existente.

## L - Liskov Substitution Principle

Preferir composición frente a herencia cuando no exista una necesidad clara.

## I - Interface Segregation Principle

Crear interfaces específicas y con responsabilidades reducidas (por ejemplo `DAO<T>`, `ModelProvider`).

## D - Dependency Inversion Principle

Depender de abstracciones cuando aporte claridad al diseño (el controlador recibe `DAO<T>`, no `XxxJdbcDAO`).

---

# Estructura recomendada

```text
proyecto
├── pom.xml
├── .gitignore
├── README.md
├── PLANNING.md
└── src
    └── main
        ├── java
        │   ├── module-info.java
        │   └── com.cesur.appexamen
        │       ├── Launcher
        │       ├── AppLauncher                       (extends Application)
        │       ├── common
        │       │   ├── SceneNavigator
        │       │   └── AppContext
        │       ├── controllers
        │       │   ├── MascotaController
        │       │   ├── MainController
        │       │   └── VisitaController
        │       ├── data                      
        │       │   ├── DAO                   (interfaz)
        │       │   ├── XxxJdbcDAO
        │       │   ├── DataSourceFactory
        │       │   └── DataBaseInitializer
        │       └── models
        │           ├── Visita
        │           └── Mascota
        └── resources
            └── org/example/app
                ├── style.css
                ├── imagenes (*.png)
                └── views
                    ├── altamascota-view.fxml
                    ├── main-view.fxml
                    └── fichamascota-view.fxml
```

El paquete raíz, los nombres de vistas y de clases se ajustan a cada práctica.

---

# Requisitos específicos de la práctica

(Rellenar por práctica.)

---

# Responsabilidades Arquitectónicas (Vista, Controlador, Servicio, Datos)

- **Vista (FXML)**: sólo define la interfaz. Cada vista declara su `fx:controller`, usa `fx:id` para los componentes y `onAction="#metodo"` para los eventos. Los estilos van en `style.css` mediante `styleClass`, no en línea.
- **Controlador**: uno por vista. Implementa `Initializable`, inicializa componentes en `initialize()` (nunca en el constructor, donde los `@FXML` aún no están inyectados), maneja eventos, enlaza datos y actualiza la UI. No escribe SQL ni contiene reglas de negocio.
- **Servicio** (si existe): lógica de negocio y validaciones. Lo usa el controlador.
- **DAO**: acceso a persistencia mediante JDBC y `DataSource`. Sin lógica de negocio ni de interfaz.
- La dirección de las dependencias es estrictamente unidireccional: `Vista` → `Controlador` → `Servicio` → `DAO` → `Base de datos`.
- La inyección de dependencias en controladores se hace por **constructor** usando `FXMLLoader.setControllerFactory(...)` desde `SceneNavigator`, declarando los atributos como `private final`.
- La navegación entre pantallas se centraliza en `SceneNavigator` (cambio de `Scene` sobre el `Stage` principal).
- Los datos compartidos entre ventanas (usuario logueado, elemento seleccionado) se guardan en `AppContext` (singleton con `ObservableMap`) o se pasan mediante un método del controlador destino obtenido con `fxmlLoader.getController()`.

# Permitido

- Uso del stack: Java 27, Maven, JavaFX, FXML, Scene Builder, CSS, Lombok y, si la práctica lo requiere, MySQL/JDBC o LangChain4j.
- Proyecto Maven con `module-info.java`, clase `Launcher` (con `main`) que lanza la clase `App` que extiende `Application`.
- Lectura obligatoria de credenciales y claves mediante variables de entorno, lanzando una excepción descriptiva si faltan.
- Inicialización de la base de datos desde `App` con `DataBaseInitializer` a partir de `init.sql` (estructura) y `data.sql` (datos, sólo si la tabla está vacía).
- `DataSourceFactory` como singleton perezoso que devuelve el `DataSource`.
- Layouts de JavaFX (`BorderPane`, `VBox`, `HBox`, `GridPane`, `FlowPane`, `StackPane`, `AnchorPane`, `SplitPane`).
- Controles: `Label`, `Button`, `TextField`, `PasswordField`, `TextArea`, `CheckBox`, `RadioButton` + `ToggleGroup`, `ChoiceBox`, `ComboBox`, `ListView`, `TableView`, `DatePicker`, `Spinner`, `Slider`, `ImageView`, `MenuBar`, `Alert`, `FileChooser`.
- `TableView` con `setCellValueFactory` mediante lambda (preferido frente a `PropertyValueFactory`) y `setCellFactory` para dar formato.
- Listas y tablas alimentadas con `ObservableList` (`FXCollections.observableArrayList()`), cargadas en `initialize()`.
- Propiedades observables (`SimpleStringProperty`, etc.), `ChangeListener`, `bind()`, `bindBidirectional()` y `Bindings.when(...)`.
- Escucha de selección con `getSelectionModel().selectedItemProperty().addListener(...)`.
- `Alert` (`INFORMATION`, `WARNING`, `ERROR`, `CONFIRMATION`) para informar al usuario de errores y confirmaciones.
- Ventanas modales con `Stage` + `Modality.WINDOW_MODAL` cuando la práctica lo pida.
- Conversión entre `LocalDate` y `Date` con `ZoneId.systemDefault()`.
- Tareas largas (llamadas a red o a IA) con `CompletableFuture.supplyAsync(...)` y actualización de la UI dentro de `Platform.runLater(...)`, gestionando el error con `exceptionally(...)` y un `Alert`.
- Retorno de `Optional<T>` en búsquedas unitarias y listas vacías en búsquedas múltiples.
- Cierre automático de recursos (`Connection`, `PreparedStatement`, `ResultSet`, `InputStream`) con `try-with-resources`.
- Lombok al máximo posible en modelos y DAOs.
- Fase de análisis y propuesta de un plan en modo de sólo lectura antes de efectuar cualquier modificación de código.
- Commits atómicos por historia de usuario, realizados por el usuario con el mensaje que da el agente.

# Restricciones

- Es imprescindible trabajar en todo momento *sólo con lo que hay en "C:\Users\Usuario\Desktop\Ejercicios"* y en los proyectos de referencia (`HelloIAFx`, `InventarioAppG1`) y el tema "T2 - Desarrollo de interfaces con JavaFX". NO inventes.
- **Uso de nulos**: prohibido devolver o manejar `null`. `Optional` en búsquedas unitarias y listas vacías en múltiples (evitando `Optional<List<T>>`). Los accesos a `AppContext` que puedan no existir devuelven `Optional`.
- **Llamadas a `Optional.get()`**: prohibido sin comprobar antes con `isPresent()`; preferir `ifPresent`, `ifPresentOrElse`, `orElse` u `orElseThrow`. Prohibido `Optional` como atributo o parámetro.
- **Inicialización en el constructor del controlador**: prohibido acceder a atributos `@FXML` en el constructor; usar siempre `initialize()`.
- **Posiciones absolutas**: prohibido maquetar con `layoutX`/`layoutY` o `AnchorPane` con coordenadas fijas como base de la vista; usar layouts relativos para adaptarse al redimensionado.
- **Estilos en línea**: evitar `style="..."` en FXML y `setStyle(...)` en Java salvo casos puntuales; usar `style.css` con `styleClass`.
- **Lógica en la vista**: prohibido `<?language javascript?>` o código dentro del FXML; los eventos se enlazan con `#metodo` del controlador.
- **SQL o reglas de negocio en controladores**: prohibido. El controlador delega en el servicio o DAO.
- **Bloqueo del hilo de JavaFX**: prohibido ejecutar llamadas de red o IA directamente en un manejador de eventos. Usar `CompletableFuture` + `Platform.runLater`.
- **Multihilo manual**: prohibido `new Thread()`, `synchronized` y `Timer` sin `Platform.runLater`. Sólo se admite `CompletableFuture` para tareas largas.
- **Instrucciones de flujo abrupto**: prohibido `break`, `continue` o `return;` sin valor.
- **Tipos primitivos en atributos**: prohibido `int`, `long`, `double`, `boolean` en atributos del dominio; usar sus wrappers.
- **Concatenación de SQL e inyección**: prohibido construir SQL concatenando cadenas (incluido partir la query con `+`). Usar una única cadena literal/text block con `PreparedStatement` y `?`. Prohibido `Statement` con datos variables.
- **Comentarios tradicionales**: prohibidos (`//`, `/* */`, `<!-- -->`). Documentación sólo con JavaDoc.
- **Excepciones**: prohibido propagar `SQLException` fuera de la capa de datos o capturar `Exception` genérica. Capturar excepciones específicas, nunca `catch` vacío, y mostrar al usuario un `Alert` con un mensaje claro cuando el error le afecte.
- **Credenciales en código fuente**: prohibido hardcodear credenciales o claves de API. Leerlas con `System.getenv(...)`; prohibido usar valores por defecto (`.orElse("")`) si faltan: debe lanzarse una excepción indicándolo.
- **Accesibilidad**: todo control interactivo debe tener `mnemonicParsing="true"` con mnemónico (`_Guardar`) y un `Tooltip` descriptivo.
- **Recursos**: rutas de FXML, CSS e imágenes relativas a `resources` (`@../style.css`, `getResource("views/...")`). Prohibido usar rutas absolutas del disco.
- **Código comentado y temporales en Git**: prohibido commitear código comentado o `target/`, `.env`, `.idea/workspace.xml` y demás ficheros de IDE ignorados en `.gitignore`.
- No hagas sobreingeniería.

# Especificaciones del código

- No se permite crear datos manualmente dentro del código; los datos iniciales salen de `data.sql` o del fichero de datos de la práctica. Las opciones fijas de un `ChoiceBox`/`ComboBox` se extraen a constantes.
- Utilizar variables booleanas descriptivas cuando sea necesario.
- Se permite `return valor;` cuando el método deba devolver un resultado.
- Validaciones de formulario en métodos privados con nombre descriptivo (por ejemplo `hayCamposVacios()`), informando con un `Alert`.
- Lee las instrucciones de las clases.
- Usa el esqueleto de las clases y vistas ya existentes. Antes de añadir o modificar algún método, vista o `fx:id`, pregúntame.
- Usa un código sencillo de entender para los alumnos. No optimices.
- Usa `Optional` en vez de `null`.
- `App` prepara lo necesario (base de datos, `SceneNavigator`, dependencias) y muestra la primera vista.
- Si se usa BD, `init.sql` contiene la estructura y `data.sql` los `INSERT`.
- La ruta de referencia es para orientarte, no para incluirlo todo. Si la práctica no usa BD o IA, no añadas esas capas.

---

# Lista de comprobación

Antes de finalizar una implementación comprobar:

- [ ] Cada clase tiene una única responsabilidad y cada vista su controlador.
- [ ] Los componentes `@FXML` se inicializan en `initialize()`, no en el constructor.
- [ ] Los `fx:id` y `onAction` del FXML coinciden con el controlador.
- [ ] El paquete del controlador está abierto a `javafx.fxml` en `module-info.java`.
- [ ] Layouts relativos, estilos en `style.css`, mnemónicos y tooltips en los controles.
- [ ] Los métodos están nombrados en español.
- [ ] Existe JavaDoc en elementos públicos.
- [ ] No se utilizan `break`, `continue` ni `return;`.
- [ ] No hay `null`; se usa `Optional` o listas vacías.
- [ ] Se utilizan wrappers en lugar de primitivos en atributos.
- [ ] Las tareas largas no bloquean el hilo de JavaFX.
- [ ] Se respetan los principios SOLID.
- [ ] El código es comprensible para un estudiante de 2º DAM.
- [ ] `mvn clean compile` sin errores y la historia comprobada al ejecutar con `mvn clean javafx:run`.
- [ ] Se entrega el mensaje de commit exacto de la historia.
- [ ] A la hora de planearlo, indicar cómo se pondrán las vistas, controladores y métodos.
