package es.iesluisbraille.accesodatos.almacenamiento.csv;

import es.iesluisbraille.accesodatos.entidades.Pago;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PagoCsvAlmacenamientoTest {
    @TempDir
    Path directorioTemporal;

    @Test
    void guardaYRecuperaPagosIncluyendoAltasIndividuales() {
        PagoCsvAlmacenamiento almacenamiento =
                new PagoCsvAlmacenamiento(directorioTemporal.toString());
        Pago primero = new Pago(
                1, 4, LocalDate.of(2025, 6, 14), 37.5f, 23.75f, "Gasolina 95"
        );
        Pago segundo = new Pago(
                2, 5, LocalDate.of(2025, 6, 15), 48.25f, 29.5f, "Diésel"
        );

        assertTrue(almacenamiento.obtenerTodos().isEmpty());
        almacenamiento.guardarTodos(List.of(primero));
        almacenamiento.guardar(segundo);

        Collection<Pago> recuperados = almacenamiento.obtenerTodos();

        assertEquals(2, recuperados.size());
        assertPago(primero, recuperados.stream()
                .filter(pago -> pago.getId() == 1)
                .findFirst()
                .orElseThrow());
        assertPago(segundo, recuperados.stream()
                .filter(pago -> pago.getId() == 2)
                .findFirst()
                .orElseThrow());
    }

    private static void assertPago(Pago esperado, Pago actual) {
        assertAll(
                () -> assertEquals(esperado.getId(), actual.getId()),
                () -> assertEquals(esperado.getIdCliente(), actual.getIdCliente()),
                () -> assertEquals(esperado.getFecha(), actual.getFecha()),
                () -> assertEquals(esperado.getImporte(), actual.getImporte(), 0.001f),
                () -> assertEquals(esperado.getLitros(), actual.getLitros(), 0.001f),
                () -> assertEquals(esperado.getCombustible(), actual.getCombustible())
        );
    }
}
