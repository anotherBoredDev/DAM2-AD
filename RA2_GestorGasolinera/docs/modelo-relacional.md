# Modelo relacional: estaciones y fichas

## Alcance

Este documento describe la parte inicial del modelo persistente: las gasolineras y sus fichas de facturación. Cada ficha pertenece a una única gasolinera y una gasolinera tiene exactamente una ficha.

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
| `gasolinera_id` | `INT UNSIGNED` | Sí | Ninguno | Identificador técnico compartido y clave primaria de la ficha; referencia a `gasolinera(id)`. |
| `codigo_configuracion` | `VARCHAR(30)` | Sí | Ninguno | Código visible y único para soporte. |
| `serie_tickets` | `VARCHAR(20)` | Sí | Ninguno | Serie utilizada en los tickets. |
| `siguiente_numero` | `INT UNSIGNED` | Sí | `1` | Próximo número de ticket; debe ser mayor o igual que 1. |
| `texto_pie` | `VARCHAR(255)` | Sí | Ninguno | Texto que aparecerá al pie de los justificantes. |

`gasolinera_id` es simultáneamente clave primaria y clave foránea. Esta clave compartida hace que una ficha no pueda existir sin su estación y garantiza que una estación tenga como máximo una ficha.

## Relación estación-ficha

- Una estación debe tener exactamente una ficha.
- Una ficha solo puede pertenecer a una estación.
- No se permiten estaciones sin ficha ni fichas huérfanas.
- La ficha no tiene un `id` independiente: comparte el identificador técnico de su estación.
- La columna `codigo_configuracion` es la referencia visible de la ficha; no sustituye a `gasolinera_id`.

La ficha se crea junto a la estación dentro de una única operación JDBC transaccional. Si falla la creación de cualquiera de las dos filas, se revierte toda la operación.

## Reglas aplicadas por SQL

- `NOT NULL` impide omitir información obligatoria.
- `UNIQUE` impide repetir el código interno y el código de configuración.
- La clave primaria impide que una estación tenga varias fichas.
- La clave foránea impide referencias a estaciones inexistentes.
- `CHECK (siguiente_numero >= 1)` impide configurar un número inferior al primero disponible.
- `ON DELETE CASCADE` permite borrar una estación completa y elimina automáticamente su ficha, de manera que las pruebas puedan crear y limpiar datos sin dejar registros huérfanos.

## Responsabilidad de Java

Java valida antes de enviar los datos a MySQL y coordina la transacción. Debe rechazar campos vacíos, fechas inconsistentes, códigos en blanco y números de ticket menores que uno.

El proyecto Java no implementará modificar ni borrar estaciones. Los borrados se permiten únicamente para preparar y limpiar el entorno SQL de pruebas.
