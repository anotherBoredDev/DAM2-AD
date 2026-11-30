package es.iesluisbraille.accesodatos.gestores;

import es.iesluisbraille.accesodatos.AlmacenamientoEnMemoria;
import es.iesluisbraille.accesodatos.entidades.Cliente;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClienteGestorTest {
    @Test
    void cargaClientesYAsignaElSiguienteIdTrasElMayor() {
        AlmacenamientoEnMemoria<Cliente> almacenamiento = new AlmacenamientoEnMemoria<>(List.of(
                new Cliente(2, "Ana", "111", "AAA111"),
                new Cliente(8, "Luis", "222", "BBB222")
        ));
        ClienteGestor gestor = new ClienteGestor(almacenamiento);

        Cliente registrado = gestor.registrarCliente("Marta", "333", "ccc333");

        assertEquals(9, registrado.getId());
        assertEquals("CCC333", registrado.getMatricula());
        assertEquals(3, gestor.conseguirTodosClientes().size());
    }

    @Test
    void rechazaMatriculaDuplicadaSinAnadirOtroCliente() {
        Cliente existente = new Cliente(1, "Ana", "111", "AAA111");
        ClienteGestor gestor = new ClienteGestor(
                new AlmacenamientoEnMemoria<>(List.of(existente))
        );

        Cliente registrado = gestor.registrarCliente("Otra persona", "222", "aaa111");

        assertNull(registrado);
        assertEquals(1, gestor.conseguirTodosClientes().size());
    }

    @Test
    void buscaPorNombreTelefonoOMatriculaIgnorandoMayusculas() {
        Cliente cliente = new Cliente(4, "Alicia", "555-AB", "XYZ987");
        ClienteGestor gestor = new ClienteGestor(
                new AlmacenamientoEnMemoria<>(List.of(cliente))
        );

        assertEquals(List.of(cliente), gestor.buscarClienteCualquierCoincidencia("ali"));
        assertEquals(List.of(cliente), gestor.buscarClienteCualquierCoincidencia("555-ab"));
        assertEquals(List.of(cliente), gestor.buscarClienteCualquierCoincidencia("xyz"));
        assertTrue(gestor.buscarClienteCualquierCoincidencia("sin coincidencia").isEmpty());
    }

    @Test
    void buscaClientePorIdYCompruebaSuExistencia() {
        Cliente cliente = new Cliente(7, "Ana", "111", "AAA111");
        ClienteGestor gestor = new ClienteGestor(
                new AlmacenamientoEnMemoria<>(List.of(cliente))
        );

        assertSame(cliente, gestor.buscarClientePorId(7));
        assertNull(gestor.buscarClientePorId(99));
        assertTrue(gestor.existeClientePorId(7));
        assertFalse(gestor.existeClientePorId(99));
    }

    @Test
    void guardaLaColeccionCompletaAlFinalizar() {
        AlmacenamientoEnMemoria<Cliente> almacenamiento =
                new AlmacenamientoEnMemoria<>(List.of());
        ClienteGestor gestor = new ClienteGestor(almacenamiento);
        Cliente registrado = gestor.registrarCliente("Eva", "444", "EEE444");

        gestor.finalizarEjecucion();

        assertEquals(1, almacenamiento.vecesGuardadaColeccion());
        assertEquals(1, almacenamiento.ultimaColeccionGuardada().size());
        assertSame(registrado, almacenamiento.ultimaColeccionGuardada().getFirst());
    }
}
