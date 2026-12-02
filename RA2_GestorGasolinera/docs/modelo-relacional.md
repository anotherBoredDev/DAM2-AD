# Modelo relacional: estaciones, fichas y surtidores

## Alcance

Este documento describe las estaciones, sus fichas de facturación y sus surtidores. Cada ficha corresponde a una única gasolinera y una gasolinera debe tener una ficha. Cada surtidor pertenece a una única gasolinera; una gasolinera debe conservar al menos un surtidor registrado.

## Tabla `gasolinera`

Guarda los datos comerciales e identificativos de una estación.

| Columna | Tipo | Obligatoria | Predeterminado | Uso y restricciones |
|---|---|---|---|---|
| `id` | `INT UNSIGNED AUTO_INCREMENT` | Sí | Automático desde 1 | Identificador técnico interno. |
| `codigo_interno` | `VARCHAR(20)` | Sí | Ninguno | Referencia de negocio única en toda la empresa. |
| `nombre_comercial` | `VARCHAR(100)` | Sí | Ninguno | Nombre visible de la estación. |
| `direccion` | `VARCHAR(255)` | Sí | Ninguno | Dirección física de la estación. |
| `telefono` | `VARCHAR(25)` | Sí | Ninguno | Número de contacto. |
| `fecha_apertura` | `DATE` | Sí | Ninguno | Fecha en que la estación comenzó a prestar servicio. |

La clave primaria es `id`. `codigo_interno` tiene una restricción `UNIQUE` y no admite valores vacíos.

## Tabla `ficha_facturacion`

Guarda la configuración de emisión de tickets de una estación concreta.

| Columna | Tipo | Obligatoria | Predeterminado | Uso y restricciones |
|---|---|---|---|---|
| `id` | `INT UNSIGNED AUTO_INCREMENT` | Sí | Automático desde 1 | Identificador técnico de la ficha. |
| `gasolinera_id` | `INT UNSIGNED` | Sí | Ninguno | Referencia a `gasolinera(id)`; tiene restricción `UNIQUE`. |
| `codigo_configuracion` | `VARCHAR(30)` | Sí | Ninguno | Código visible y único para soporte. |
| `serie_tickets` | `VARCHAR(20)` | Sí | Ninguno | Serie utilizada en los tickets. |
| `siguiente_numero` | `INT UNSIGNED` | Sí | `1` | Próximo número de ticket; debe ser mayor o igual que 1. |
| `texto_pie` | `VARCHAR(255)` | Sí | Ninguno | Texto que aparecerá al pie de los justificantes. |

`id` es la clave primaria técnica de la ficha. `gasolinera_id` es obligatoria, única y clave foránea hacia `gasolinera(id)`. Esta combinación impide fichas huérfanas y hace que una estación tenga como máximo una ficha. No garantiza por sí sola que toda estación tenga ficha: esa parte se consigue confirmando el alta de estación y ficha en una única transacción de aplicación.

La columna `codigo_configuracion` es la referencia visible de la ficha; no sustituye a `id` ni a `gasolinera_id`.

## Tabla `surtidor`

Guarda cada equipo dispensador y su adscripción actual a una estación.

| Columna | Tipo | Obligatoria | Predeterminado | Uso y restricciones |
|---|---|---|---|---|
| `id` | `INT UNSIGNED AUTO_INCREMENT` | Sí | Automático desde 1 | Identificador técnico interno. |
| `codigo_equipo` | `VARCHAR(30)` | Sí | Ninguno | Código de equipo único en toda la empresa; referencia de negocio, no clave primaria. |
| `numero_visible` | `INT UNSIGNED` | Sí | Ninguno | Número positivo que identifica visualmente el surtidor dentro de su estación. |
| `tipo_combustible` | `VARCHAR(20)` | Sí | Ninguno | Valor permitido: `GASOLINA95` o `DIESEL`. |
| `estado_servicio` | `VARCHAR(20)` | Sí | Ninguno | Valor permitido: `EN_SERVICIO` o `AVERIADO`. |
| `gasolinera_id` | `INT UNSIGNED` | Sí | Ninguno | Estación a la que pertenece el surtidor; clave foránea a `gasolinera(id)`. |

La clave primaria es `id`. `codigo_equipo` es único en toda la empresa. La combinación `(gasolinera_id, numero_visible)` también es única, de modo que un número puede repetirse en estaciones distintas, pero no dentro de una misma estación.

La relación se representa mediante una clave foránea obligatoria en `surtidor`, no mediante una tabla intermedia. Esto garantiza que cada surtidor tenga una estación existente y que no se guarde sin destino. La tabla intermedia no aportaría datos propios en el alcance actual y permitiría que existiera un surtidor sin asociación.

## Reglas y acciones referenciales

- Las claves primarias son identificadores técnicos; los códigos internos, de configuración y de equipo son referencias de negocio con restricciones `UNIQUE`.
- `NOT NULL` impide omitir los datos obligatorios.
- Los `CHECK` impiden códigos vacíos, números visibles inferiores a 1 y valores de combustible o estado ajenos a los enumerados.
- La FK de `ficha_facturacion` impide fichas huérfanas. Su `ON DELETE CASCADE` elimina la ficha si se elimina su estación.
- La FK de `surtidor` impide surtidores huérfanos. `ON DELETE RESTRICT` impide eliminar una estación mientras tenga surtidores asociados.
- La FK y la restricción `UNIQUE` de surtidores no garantizan que cada estación tenga al menos uno. No se resuelve con una tabla intermedia ni con una restricción simple de fila.

## Altas, traslados y retirada de surtidores

El alta de una estación debe incluir su ficha y al menos un surtidor antes de confirmar la operación. La aplicación deberá coordinar las inserciones en una transacción y revertirlas si alguna falla. La FK no impide que una estación quede confirmada sin surtidores si se inserta directamente en SQL o si la aplicación no coordina correctamente el alta.

Un traslado modifica `surtidor.gasolinera_id`. Debe comprobar que la estación de origen conserve al menos otro surtidor y que el número visible no esté ocupado en la estación de destino. La base de datos garantiza esta última condición con la restricción `UNIQUE`; la comprobación de que la estación de origen no quede vacía requiere coordinación transaccional.

Retirar un surtidor significa eliminar su registro, no dejarlo sin estación. Solo se permite si la estación conserva al menos otro surtidor. Antes de ejecutar una baja o traslado, la futura operación de aplicación deberá bloquear las estaciones afectadas, comprobar sus surtidores y realizar el cambio dentro de una transacción. Las operaciones concurrentes que afecten a la misma estación deben respetar el mismo bloqueo; un recuento previo sin bloqueo no evita que dos operaciones simultáneas retiren los últimos surtidores.

Estas operaciones JDBC aún no se implementan en esta fase. El esquema sí impide surtidores sin estación y duplicidades, pero la cardinalidad mínima de un surtidor por estación queda como regla pendiente de la lógica transaccional de la siguiente fase.

## Representación Java

`Gasolinera` y `FichaFacturacion` representan sus respectivos registros. `Surtidor` conserva una referencia a un objeto `Gasolinera`, sin mantener una colección bidireccional de surtidores en la estación.

`TipoCombustible` y `EstadoServicio` limitan los valores posibles en Java. Las entidades validan los requisitos locales: campos obligatorios, identificadores positivos cuando ya están asignados y número visible positivo. No comprueban unicidad global o por estación; esas reglas corresponden a MySQL. La entidad tampoco puede garantizar que la estación conserve surtidores durante un traslado o una retirada, porque esa decisión depende de varios registros y de concurrencia.

Las clases de dominio no abren conexiones ni ejecutan SQL. La creación conjunta y las futuras operaciones de traslado y retirada se coordinarán desde la capa de aplicación con transacciones JDBC.
