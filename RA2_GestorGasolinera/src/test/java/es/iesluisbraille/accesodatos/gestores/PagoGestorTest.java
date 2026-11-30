package es.iesluisbraille.accesodatos.gestores;

import es.iesluisbraille.accesodatos.AlmacenamientoEnMemoria;
import es.iesluisbraille.accesodatos.entidades.Pago;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PagoGestorTest {
    @Test
    void cargaPagosYAsignaElSiguienteIdTrasElMayor() {
        AlmacenamientoEnMemoria<Pago> almacenamiento = new AlmacenamientoEnMemoria<>(List.of(
                new Pago(3, 10, LocalDate.of(2025, 1, 10), 25.50f, 18.25f, "Gasolina 95"),
                new Pago(7, 11, LocalDate.of(2025, 1, 11), 30.00f, 20.00f, "Diésel")
        ));
        PagoGestor gestor = new PagoGestor(almacenamiento);
        LocalDate fecha = LocalDate.of(2025, 2, 1);

        Pago registrado = gestor.registrarPago(12, fecha, 42.75f, 26.5f, "Gasolina 95");

        assertAll(
                () -> assertEquals(8, registrado.getId()),
                () -> assertEquals(12, registrado.getIdCliente()),
                () -> assertEquals(fecha, registrado.getFecha()),
                () -> assertEquals(42.75f, registrado.getImporte(), 0.001f),
                () -> assertEquals(26.5f, registrado.getLitros(), 0.001f),
                () -> assertEquals("Gasolina 95", registrado.getCombustible()),
                () -> assertEquals(3, gestor.conseguirTodosPagos().size())
        );
    }

    @Test
    void guardaLaColeccionCompletaAlFinalizar() {
        AlmacenamientoEnMemoria<Pago> almacenamiento =
                new AlmacenamientoEnMemoria<>(List.of());
        PagoGestor gestor = new PagoGestor(almacenamiento);
        Pago registrado = gestor.registrarPago(
                2,
                LocalDate.of(2025, 3, 4),
                16.25f,
                10.5f,
                "Diésel"
        );

        gestor.finalizarEjecucion();

        assertEquals(1, almacenamiento.vecesGuardadaColeccion());
        assertEquals(1, almacenamiento.ultimaColeccionGuardada().size());
        assertSame(registrado, almacenamiento.ultimaColeccionGuardada().getFirst());
    }
}
