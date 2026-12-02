package es.iesluisbraille.accesodatos.entidades;

public final class Surtidor {
    private final Long id;
    private final String codigoEquipo;
    private final long numeroVisible;
    private final TipoCombustible tipoCombustible;
    private final EstadoServicio estadoServicio;
    private final Gasolinera gasolinera;

    public Surtidor(
            Long id,
            String codigoEquipo,
            long numeroVisible,
            TipoCombustible tipoCombustible,
            EstadoServicio estadoServicio,
            Gasolinera gasolinera
    ) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("El id debe ser positivo cuando está informado");
        }
        if (numeroVisible <= 0) {
            throw new IllegalArgumentException("El número visible debe ser positivo");
        }
        this.id = id;
        this.codigoEquipo = textoObligatorio(codigoEquipo, "El código de equipo");
        this.numeroVisible = numeroVisible;
        this.tipoCombustible = valorObligatorio(tipoCombustible, "El tipo de combustible");
        this.estadoServicio = valorObligatorio(estadoServicio, "El estado de servicio");
        this.gasolinera = valorObligatorio(gasolinera, "La gasolinera");
    }

    private static String textoObligatorio(String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(nombreCampo + " no puede estar vacío");
        }
        return valor;
    }

    private static <T> T valorObligatorio(T valor, String nombreCampo) {
        if (valor == null) {
            throw new IllegalArgumentException(nombreCampo + " es obligatorio");
        }
        return valor;
    }

    public Long getId() {
        return id;
    }

    public String getCodigoEquipo() {
        return codigoEquipo;
    }

    public long getNumeroVisible() {
        return numeroVisible;
    }

    public TipoCombustible getTipoCombustible() {
        return tipoCombustible;
    }

    public EstadoServicio getEstadoServicio() {
        return estadoServicio;
    }

    public Gasolinera getGasolinera() {
        return gasolinera;
    }
}
