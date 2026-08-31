# Trabajo Práctico N.º 1 — Persistencia
**Arquitecturas Web (TUDAI)**

Respuestas escritas del TP. Los incisos de código (1, 2, 3, 5, 6, 8) están
implementados en el proyecto `JDBCBasico`.

---

## Estado de los incisos

- **Inciso 1 — JDBC + Derby:** `BaseDeDatosDerby.java` (base embebida, sin servidor).
- **Inciso 2 — JDBC + MySQL (Docker):** `BaseDeDatos.java`, conectando a un MySQL en contenedor.
- **Inciso 3 — Patrón DAO:** `Persona`, `PersonaDAO` (interfaz), `DAOFactory` (abstracta),
  `MySQLDAOFactory` + `MySQLPersonaDAO`, `DerbyDAOFactory` + `DerbyPersonaDAO`, y
  `PersonaService`. Cambiar de base = cambiar la constante `DAOFactory.MYSQL` / `DAOFactory.DERBY`.

---

## Explicación de las clases y métodos

### Modelo

**`Persona`** — Encapsula los datos de una persona (id, nombre, apellido, edad). Es el
"Transfer Object" del patrón: viaja entre el DAO y el servicio.
- Dos constructores: uno sin `id` (para personas nuevas, el id lo genera la base) y uno
  completo (para las que se leen de la base, que ya tienen id).
- `toString()`: define cómo se imprime una persona.

### Interfaz y fábricas (el corazón del patrón DAO)

**`PersonaDAO`** (interfaz) — Define QUÉ operaciones existen (`crearTabla`, `insertar`,
`obtenerTodas`) sin decir CÓMO ni contra qué base. Cada motor implementa esta interfaz a su
manera. Es lo que permite que el resto del código no dependa de la base concreta.

**`DAOFactory`** (abstracta) — Fábrica que abstrae los detalles de conexión a cada tipo de base.
- Constantes `MYSQL` y `DERBY`: identifican el tipo de base.
- `getDAOFactory(int tipoBase)`: método estático que, según la constante, devuelve la fábrica
  concreta correspondiente. Es el punto donde se decide qué base se usa.
- `getPersonaDAO()`: abstracto; cada fábrica concreta lo implementa devolviendo su propio DAO.

**`MySQLDAOFactory`** / **`DerbyDAOFactory`** — Fábricas concretas. Encapsulan la conexión a SU base.
- `crearConexion()`: centraliza la creación de la conexión (URL, usuario, password para MySQL;
  URL embebida para Derby). Si cambian los datos de conexión, se toca solo acá.
- `getPersonaDAO()`: devuelve el DAO concreto de ese motor.

### Implementaciones concretas

**`MySQLPersonaDAO`** / **`DerbyPersonaDAO`** — Implementan `PersonaDAO`. Acá vive el SQL real.
Mismos métodos, distinta sintaxis según el motor.
- `crearTabla()`: ejecuta el `CREATE TABLE`. En MySQL usa `AUTO_INCREMENT` e `IF NOT EXISTS`;
  en Derby usa `IDENTITY` y atrapa el error `X0Y32` ("la tabla ya existe"), porque Derby no
  soporta `IF NOT EXISTS`.
- `insertar(Persona)`: usa un `PreparedStatement` (con `?`) para insertar de forma segura.
- `obtenerTodas()`: ejecuta un `SELECT`, recorre el `ResultSet` fila por fila y arma una
  `List<Persona>`. Es la traducción manual de filas a objetos.

### Servicio

**`PersonaService`** — La lógica de negocio. Recibe un `PersonaDAO` ya construido y trabaja con
él sin saber qué base hay detrás.
- `inicializarTabla()`, `agregar(Persona)`, `listarTodas()`: delegan en el DAO. `listarTodas()`
  es el "servicio que retorna la lista de todas las personas" que pide el inciso 3.

### Programas ejecutables

**`Main`** — Demuestra el patrón DAO (inciso 3). Pide la fábrica (`getDAOFactory(MYSQL)`),
obtiene el DAO, se lo pasa al servicio, crea la tabla, inserta y lista. Cambiar `MYSQL` por
`DERBY` hace que todo corra contra la otra base sin tocar nada más.

**`BaseDeDatos`** (inciso 2) y **`BaseDeDatosDerby`** (inciso 1) — Las versiones "planas",
previas al DAO: conexión, SQL y lógica mezclados en un único `main`. Se conservan como
evidencia de los incisos 1 y 2.

## Inciso 4 — Ventajas y desventajas de la implementación basada en DAO

### Ventajas (respecto a las versiones planas de los incisos 1 y 2)

1. **Cambio de base de datos controlado (modificabilidad).** Pasar de MySQL a Derby
   solo requiere cambiar una constante en `Main`. En las versiones planas habría que
   reescribir el código de acceso a datos. Es la principal ventaja del patrón.
2. **Separación de responsabilidades (Single Responsibility).** El SQL vive en el DAO,
   la lógica de negocio en el servicio y los datos en la clase `Persona`. En la versión
   plana todo estaba mezclado en un único `main`.
3. **Independencia de la tecnología.** El servicio trabaja contra la interfaz `PersonaDAO`,
   sin conocer si detrás hay MySQL o Derby.
4. **Testeabilidad.** Se puede probar el servicio con una implementación de `PersonaDAO`
   en memoria, sin necesidad de una base real.
5. **Mantenimiento centralizado.** Un cambio de host, usuario o contraseña se realiza en un
   único lugar (la fábrica concreta), no en cada consulta.

### Desventajas

1. **Mayor complejidad y más clases.** Para un caso chico se pasa de un archivo a varios;
   el patrón puede resultar sobre-ingeniería.
2. **Costo de performance.** La capa de indirección agrega un costo marginal. Además, la
   implementación abre y cierra una conexión por operación, lo que sí impacta y se
   resolvería con un pool de conexiones.
3. **Duplicación entre implementaciones.** `MySQLPersonaDAO` y `DerbyPersonaDAO` repiten
   estructura. Con muchas entidades por muchas bases, la cantidad de clases crece mucho.
4. **La abstracción tiene fugas.** Las diferencias entre motores igual aparecen: MySQL usa
   `AUTO_INCREMENT` e `IF NOT EXISTS`; Derby usa `IDENTITY` y no soporta `IF NOT EXISTS`.
5. **No resuelve el mapeo objeto-relacional.** Se sigue escribiendo SQL a mano y
   traduciendo `ResultSet` a objetos manualmente. Esto lo resuelven los incisos 5–8 con
   JPA/Hibernate.

---

## Inciso 7 — Ventajas y desventajas de JPA respecto a las implementaciones sin JPA (incisos 1 y 2)

### Ventajas

1. **Menos código: no se escribe SQL.** Insertar y listar personas no requirió ni un
   `INSERT` ni un `SELECT`: Hibernate los generó automáticamente (visible en consola con
   `show_sql`). En los incisos 1 y 2, cada operación era SQL escrito a mano.
2. **Mapeo objeto-relacional automático.** No hubo que traducir el `ResultSet` a objetos
   `Persona` fila por fila; se trabaja directamente con objetos.
3. **Portabilidad entre motores.** Pasar de MySQL a Derby consistió en cambiar el nombre de
   la persistence-unit; la entidad `Persona` no se modificó.
4. **Gestión automática del esquema.** Con `hbm2ddl.auto=update`, Hibernate crea y actualiza
   las tablas a partir de la entidad, evitando los `CREATE TABLE` manuales (que además
   diferían entre MySQL y Derby).

### Desventajas

1. **Curva de aprendizaje y comportamiento "mágico".** Configurar y depurar es más difícil:
   `persistence.xml`, nombre de la unit, provider, dialect. Un error menor produce trazas
   largas y poco claras.
2. **La abstracción tiene fugas.** Pese a prometer portabilidad, las diferencias del motor
   aparecieron igual: `@GeneratedValue(AUTO)` eligió `SEQUENCE` en Derby (que chocó con la
   columna `GENERATED ALWAYS`) e `IDENTITY` en MySQL; y MySQL sobre Linux distingue
   mayúsculas, por lo que la tabla `Persona` que JPA deriva de la clase no era la misma
   `persona` del JDBC. Hubo que entender el motor de todos modos.
3. **Menos control sobre el SQL generado.** Hibernate decide las consultas; para
   optimizaciones finas se pierde control, con riesgos clásicos como el problema N+1.
4. **Mayor overhead y dependencias pesadas.** Hibernate agrega varios `.jar` y un costo de
   arranque (creación del `EntityManagerFactory`), además de sensibilidad a versiones (javax
   en Hibernate 5.6 vs jakarta en 6, y compatibilidad con la versión de Java).

En síntesis: JPA gana en productividad y mantenibilidad cuando el modelo es estándar; JDBC
directo da control fino y menos overhead, pero a costa de mucho más código repetitivo.
