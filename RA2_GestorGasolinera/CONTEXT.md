# Contexto del proyecto: GestorGasolinera

## Propósito y estado

Aplicación de consola para registrar y consultar clientes y pagos de repostaje. El flujo operativo existente mantiene esos datos en memoria mientras se ejecuta y los persiste en ficheros CSV o JSON.

El proyecto también contiene el modelo Java y el diseño relacional inicial de estaciones, fichas de facturación y surtidores. Ese modelo todavía no está conectado al flujo de consola ni dispone de operaciones de persistencia JDBC. La dependencia del driver MySQL permite preparar esa integración, pero por sí sola no implica que haya conexiones o consultas JDBC implementadas.

## Tecnologías y organización

- Java 21 y Maven.
- MySQL Connector/J 26.10.0 como dependencia; no hay actualmente implementación de acceso JDBC.
- Pruebas con JUnit Jupiter 5.12.2, ejecutadas mediante Maven Surefire 3.5.3.
- El paquete base es `es.iesluisbraille.accesodatos`; `Main` permanece en este
  paquete como punto de entrada y lugar de composición de dependencias.
- Las clases se organizan en subpaquetes según su responsabilidad:
  - `entidades`: `Cliente`, `Pago`, `Gasolinera`, `FichaFacturacion`, `Surtidor` y los enums `TipoCombustible` y `EstadoServicio`.
  - `gestores`: `ClienteGestor` y `PagoGestor`.
  - `almacenamiento`: la interfaz genérica `Almacenamiento<T>`.
  - `almacenamiento.csv` y `almacenamiento.json`: implementaciones de almacenamiento
    para `Cliente` y `Pago` en sus respectivos formatos.
  - `consola`: `MenuPrincipal`, `LectorConsola` y `AsistenteMigracionCsvJson`.
  - `migracion`: `MigracionCsvToJson` y `ResultadoMigracion`.
- Los ficheros de datos de la ejecución normal se guardan en `datos/`.

## Pruebas automatizadas

Las pruebas se encuentran en `src/test/java`, organizadas según los paquetes de
producción, y se ejecutan con `mvn test`. La suite actual contiene 23 pruebas:

- Los gestores se prueban con `AlmacenamientoEnMemoria`, un doble de prueba que
  permite verificar carga, reglas de negocio y guardado sin acceder a ficheros.
- Los almacenamientos CSV y JSON se prueban mediante escritura y lectura en
  directorios temporales.
- La migración verifica el origen CSV y el destino JSON en rutas separadas, además
  del comportamiento ante destinos completos o parciales.
- `LectorConsola` y `AsistenteMigracionCsvJson` se prueban con entradas de consola
  controladas mediante `Scanner`.

## Componentes

### `Main` (`es.iesluisbraille.accesodatos`)

Punto de entrada y lugar donde se construyen y conectan las dependencias:

1. Crea un `Scanner` y un `LectorConsola`.
2. Define `DIRECTORIO_ALMACENAMIENTO` como ubicación común y crea los almacenamientos
   JSON de clientes y pagos con ese destino.
3. Crea `MigracionCsvToJson` con el mismo destino y `AsistenteMigracionCsvJson`
   con el lector y el migrador; inicia el asistente.
4. Crea `ClienteGestor` y `PagoGestor`, inyectándoles los almacenamientos JSON.
5. Crea e inicia `MenuPrincipal`, inyectándole los gestores y el lector.
6. Cierra el `Scanner` al finalizar.

`Main` configura las dependencias, pero no contiene la interacción ni las
comprobaciones del flujo de migración.

### `MenuPrincipal` (`es.iesluisbraille.accesodatos.consola`)

Controla el flujo de interacción por consola: muestra las opciones, recoge los
datos necesarios, llama a los gestores y presenta sus resultados.

Además de actuar como puente entre usuario y gestores, actualmente contiene
responsabilidades de presentación, como ordenar y formatear listados. También
realiza algunas comprobaciones asociadas al flujo de uso; por ejemplo, antes de
procesar un pago comprueba que haya clientes y que exista el cliente seleccionado.

No realiza la carga ni el guardado de las colecciones persistentes.

### `LectorConsola` (`es.iesluisbraille.accesodatos.consola`)

Helper utilizado por `MenuPrincipal` y `AsistenteMigracionCsvJson` para leer
entradas y repetir la petición cuando el formato no es válido. Ofrece lectura de
cadenas, enteros, decimales y fechas.

### `AsistenteMigracionCsvJson` (`es.iesluisbraille.accesodatos.consola`)

Gestiona la interacción de consola para la migración. Consulta al migrador si
falta alguno de los ficheros JSON de destino; cuando corresponde, pregunta si se
desea migrar, solicita el directorio CSV de origen e informa de las cantidades
migradas. No lee ni escribe directamente los datos.

### `ClienteGestor` y `PagoGestor` (`es.iesluisbraille.accesodatos.gestores`)

Mantienen colecciones de sus entidades en memoria. Al construirse, cargan esas
colecciones llamando a `obtenerTodos()` del almacenamiento recibido.

- `ClienteGestor` registra clientes, calcula el siguiente identificador,
  normaliza la matrícula a mayúsculas, evita matrículas duplicadas y permite
  buscar clientes.
- `PagoGestor` registra pagos y calcula el siguiente identificador.
- Ambos guardan la colección completa mediante `guardarTodos()` al finalizar la
ejecución.

Los gestores reciben la interfaz `Almacenamiento<T>`, no una implementación
específica, lo que permite conectarlos con las implementaciones CSV o JSON.

Las consultas de colección devuelven las colecciones mantenidas internamente por
los gestores; no se entrega una copia defensiva.

### `Almacenamiento<T>` (`es.iesluisbraille.accesodatos.almacenamiento`)

Interfaz genérica para guardar una entidad, guardar una colección y obtener
todas las entidades. No expone comprobaciones de existencia de ficheros, dado que
son específicas del almacenamiento en archivos.

No define operaciones de actualización, borrado ni búsqueda por identificador.

### Implementaciones de almacenamiento (`almacenamiento.csv` y `almacenamiento.json`)

Hay implementaciones CSV y JSON para cada entidad:

- `ClienteCsvAlmacenamiento`
- `ClienteJsonAlmacenamiento`
- `PagoCsvAlmacenamiento`
- `PagoJsonAlmacenamiento`

Cada implementación determina la ruta y el formato de su fichero. Las
implementaciones JSON serializan y leen el formato manualmente; no utilizan una
biblioteca JSON. Las clases JSON exponen `existeFichero()` como capacidad concreta
que utiliza el migrador, sin incluirla en `Almacenamiento<T>`.

En el flujo normal, `Main` define `DIRECTORIO_ALMACENAMIENTO` como `datos/` y
configura con él las implementaciones JSON utilizadas por los gestores y el
migrador. Los gestores guardan las colecciones completas al salir. Los
almacenamientos también ofrecen `guardar(T)`, aunque los gestores actuales no
lo usan para persistir cada alta inmediatamente.

Los errores de entrada/salida de los almacenamientos se comunican mediante
mensajes en consola; la interfaz no define un resultado o una excepción de
almacenamiento común.

### Entidades (`es.iesluisbraille.accesodatos.entidades`)

- `Cliente`: contiene `id`, `nombre`, `telefono` y `matricula`.
- `Pago`: contiene `id`, `idCliente`, `fecha`, `importe`, `litros` y
  `combustible`.
- `Gasolinera`: contiene `id`, código interno, nombre comercial, dirección,
  teléfono y fecha de apertura.
- `FichaFacturacion`: contiene su `id`, código de configuración, serie,
  siguiente número, texto de pie y una referencia a `Gasolinera`.
- `Surtidor`: contiene su `id`, código de equipo, número visible, tipo de
  combustible, estado de servicio y una referencia a `Gasolinera`.
- `TipoCombustible` y `EstadoServicio` limitan los valores del surtidor.

`Cliente` y `Pago` tienen atributos finales y se construyen con todos sus datos.
Sus identificadores se calculan en los gestores buscando el mayor identificador
cargado y sumándole uno. `Pago` representa la relación con un cliente mediante
`idCliente`, no mediante una referencia directa a un objeto `Cliente`.

`Gasolinera`, `FichaFacturacion` y `Surtidor` son clases finales con atributos
finales y validación local en sus constructores. Sus identificadores `Long`
pueden ser nulos antes de la persistencia para representar que MySQL aún no ha
generado el valor. `FichaFacturacion` y `Surtidor` mantienen una referencia
unidireccional a `Gasolinera`; `Gasolinera` no contiene colecciones inversas de
esas entidades. La validación Java cubre datos locales, no unicidad ni reglas
que dependen de varias filas.

### Esquema relacional actual de estaciones

El esquema SQL se encuentra en `sql/01_esquema.sql` y el diccionario y las
reglas de diseño correspondientes están en `docs/modelo-relacional.md`. El
alcance actual del esquema se limita a `gasolinera`, `ficha_facturacion` y
`surtidor`; todavía no incluye las demás áreas de la ampliación descrita en
`PRACTICA.md`.

Las tres tablas usan claves primarias técnicas autoincrementales. Los códigos
de negocio conservan su propia unicidad. Las claves foráneas impiden fichas y
surtidores huérfanos; la restricción única de `ficha_facturacion.gasolinera_id`
limita a una ficha por estación. No garantiza por sí sola que toda estación
tenga ficha. De igual modo, el esquema no garantiza que una estación conserve
al menos un surtidor. El documento relacional especifica que esas cardinalidades
mínimas deben respetarse al coordinar las altas, bajas o traslados en una
transacción de aplicación.

El esquema usa tablas InnoDB. No hay todavía scripts de datos, comprobaciones o
triggers para estas entidades ni operaciones Java que ejecuten el esquema.

### Migración CSV a JSON (`es.iesluisbraille.accesodatos.migracion`)

`MigracionCsvToJson` coordina la lectura de clientes y pagos mediante las
implementaciones CSV y su escritura mediante las implementaciones JSON. Se crea
con el directorio de destino configurado por `Main`;
`migrar(String directorioCsv)` recibe el directorio CSV de origen.
`necesitaMigracion()` indica si falta alguno de los ficheros JSON de destino.

El migrador construye directamente implementaciones concretas. Comprueba cada
fichero JSON de destino mediante `existeFichero()` y migra por separado cada
conjunto cuyo destino no exista. `ResultadoMigracion` es un `record` con el número
de clientes y pagos migrados, que `AsistenteMigracionCsvJson` muestra al usuario.

## Flujo de datos durante una ejecución

1. `Main` configura `DIRECTORIO_ALMACENAMIENTO` como `datos/` y lo comparte
   entre los almacenamientos JSON de los gestores y el migrador.
2. `AsistenteMigracionCsvJson` consulta si falta algún JSON de destino. Si falta,
   pregunta si se desea migrar y, en caso afirmativo, solicita el directorio CSV.
3. `MigracionCsvToJson` lee los CSV desde el directorio indicado y escribe los
   JSON que falten en `DIRECTORIO_ALMACENAMIENTO`.
4. Los gestores cargan los clientes y pagos desde esos almacenamientos JSON al
   construirse.
5. `MenuPrincipal` recoge las acciones del usuario y delega las operaciones en
   los gestores; los cambios se mantienen en memoria.
6. Al elegir salir, `MenuPrincipal` llama a `finalizarEjecucion()` en ambos
   gestores, que guardan sus colecciones completas en el almacenamiento JSON.

## Particularidades y limitaciones del código actual

- La migración depende directamente de implementaciones concretas CSV y JSON;
  la interacción de consola queda separada en `AsistenteMigracionCsvJson` y la
  decisión de persistencia en `MigracionCsvToJson`.
- Los gestores entregan sus colecciones internas a quien las consulta; por
  tanto, quien recibe una colección puede modificarla.
- La persistencia ordinaria se realiza al salir guardando la colección completa,
  no inmediatamente después de cada operación.
- `Pago` usa `float` para importes y litros; las nuevas entidades de estaciones
  no participan en el flujo de persistencia CSV/JSON.
- Aunque el proyecto incluye el driver MySQL y un esquema SQL parcial, la
  aplicación todavía no abre conexiones ni ejecuta consultas JDBC.
- El esquema relacional documentado cubre estaciones, fichas de facturación y
  surtidores; el resto del modelo de `PRACTICA.md`, incluido el personal, está
  pendiente de diseño e integración.

Estas particularidades describen el comportamiento actual; no constituyen una
propuesta de refactorización.
