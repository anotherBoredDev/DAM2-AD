package es.iesluisbraille.accesodatos.entidades;

import java.time.LocalDate;

public final class Gasolinera {
    private final Long id;
    private final String codigoInterno;
    private final String nombreComercial;
    private final String direccion;
    private final String telefono;
    private final LocalDate fechaApertura;

    public Gasolinera(
            Long id,
            String codigoInterno,
            String nombreComercial,
            String direccion,
            String telefono,
            LocalDate fechaApertura
    ) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("El id debe ser positivo cuando está informado");
        }
        this.id = id;
        this.codigoInterno = textoObligatorio(codigoInterno, "El código interno");
        this.nombreComercial = textoObligatorio(nombreComercial, "El nombre comercial");
        this.direccion = textoObligatorio(direccion, "La dirección");
        this.telefono = textoObligatorio(telefono, "El teléfono");
        if (fechaApertura == null) {
            throw new IllegalArgumentException("La fecha de apertura es obligatoria");
        }
        this.fechaApertura = fechaApertura;
    }

    private static String textoObligatorio(String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(nombreCampo + " no puede estar vacío");
        }
        return valor;
    }

    public Long getId() {
        return id;
    }

    public String getCodigoInterno() {
        return codigoInterno;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public LocalDate getFechaApertura() {
        return fechaApertura;
    }
}
