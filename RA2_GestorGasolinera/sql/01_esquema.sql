CREATE DATABASE IF NOT EXISTS gestor_gasolinera
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestor_gasolinera;

CREATE TABLE gasolinera (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo_interno VARCHAR(20) NOT NULL,
    nombre_comercial VARCHAR(100) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    telefono VARCHAR(25) NOT NULL,
    fecha_apertura DATE NOT NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uk_gasolinera_codigo_interno (codigo_interno),
    CONSTRAINT chk_gasolinera_codigo_interno_no_vacio
        CHECK (TRIM(codigo_interno) <> ''),
    CONSTRAINT chk_gasolinera_nombre_no_vacio
        CHECK (TRIM(nombre_comercial) <> ''),
    CONSTRAINT chk_gasolinera_direccion_no_vacia
        CHECK (TRIM(direccion) <> ''),
    CONSTRAINT chk_gasolinera_telefono_no_vacio
        CHECK (TRIM(telefono) <> '')
) ENGINE=InnoDB;

CREATE TABLE ficha_facturacion (
    gasolinera_id INT UNSIGNED NOT NULL,
    codigo_configuracion VARCHAR(30) NOT NULL,
    serie_tickets VARCHAR(20) NOT NULL,
    siguiente_numero INT UNSIGNED NOT NULL DEFAULT 1,
    texto_pie VARCHAR(255) NOT NULL,

    PRIMARY KEY (gasolinera_id),
    UNIQUE KEY uk_ficha_codigo_configuracion (codigo_configuracion),
    CONSTRAINT fk_ficha_gasolinera
        FOREIGN KEY (gasolinera_id)
        REFERENCES gasolinera (id)
        ON UPDATE RESTRICT
        ON DELETE CASCADE,
    CONSTRAINT chk_ficha_codigo_no_vacio
        CHECK (TRIM(codigo_configuracion) <> ''),
    CONSTRAINT chk_ficha_serie_no_vacia
        CHECK (TRIM(serie_tickets) <> ''),
    CONSTRAINT chk_ficha_siguiente_numero
        CHECK (siguiente_numero >= 1),
    CONSTRAINT chk_ficha_texto_pie_no_vacio
        CHECK (TRIM(texto_pie) <> '')
) ENGINE=InnoDB;
