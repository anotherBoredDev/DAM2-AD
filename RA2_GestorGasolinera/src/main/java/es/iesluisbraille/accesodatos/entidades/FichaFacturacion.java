package es.iesluisbraille.accesodatos.entidades;

public final class FichaFacturacion {
    private final Long id;
    private final String codigoConfiguracion;
    private final String serieTickets;
    private final long siguienteNumero;
    private final String textoPie;
    private final Gasolinera gasolinera;

    public FichaFacturacion(
            Long id,
            String codigoConfiguracion,
            String serieTickets,
            long siguienteNumero,
            String textoPie,
            Gasolinera gasolinera
    ) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("El id debe ser positivo cuando está informado");
        }
        if (siguienteNumero < 1) {
            throw new IllegalArgumentException("El siguiente número debe ser al menos 1");
        }
        this.id = id;
        this.codigoConfiguracion = textoObligatorio(codigoConfiguracion, "El código de configuración");
        this.serieTickets = textoObligatorio(serieTickets, "La serie de tickets");
        this.siguienteNumero = siguienteNumero;
        this.textoPie = textoObligatorio(textoPie, "El texto del pie");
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
            throw new IllegalArgumentException(nombreCampo + " es obligatoria");
        }
        return valor;
    }

    public Long getId() {
        return id;
    }

    public String getCodigoConfiguracion() {
        return codigoConfiguracion;
    }

    public String getSerieTickets() {
        return serieTickets;
    }

    public long getSiguienteNumero() {
        return siguienteNumero;
    }

    public String getTextoPie() {
        return textoPie;
    }

    public Gasolinera getGasolinera() {
        return gasolinera;
    }
}
