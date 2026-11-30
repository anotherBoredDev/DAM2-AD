package es.iesluisbraille.accesodatos.almacenamiento.json;

import es.iesluisbraille.accesodatos.entidades.Cliente;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClienteJsonAlmacenamientoTest {
    @TempDir
    Path directorioTemporal;

    @Test
    void distingueFicheroAusenteDeColeccionVacia() {
        ClienteJsonAlmacenamiento almacenamiento =
                new ClienteJsonAlmacenamiento(directorioTemporal.toString());

        assertFalse(almacenamiento.existeFichero());
        almacenamiento.guardarTodos(List.of());

        assertTrue(almacenamiento.existeFichero());
        assertTrue(almacenamiento.obtenerTodos().isEmpty());
    }

    @Test
    void guardaYRecuperaClientesIncluyendoAltasIndividuales() {
        ClienteJsonAlmacenamiento almacenamiento =
                new ClienteJsonAlmacenamiento(directorioTemporal.toString());
        Cliente primero = new Cliente(1, "Sofía", "600100200", "ABC123");
        Cliente segundo = new Cliente(2, "Álvaro", "600300400", "XYZ987");

        almacenamiento.guardarTodos(List.of(primero));
        almacenamiento.guardar(segundo);

        Collection<Cliente> recuperados = almacenamiento.obtenerTodos();

        assertEquals(2, recuperados.size());
        assertCliente(primero, recuperados.stream()
                .filter(cliente -> cliente.getId() == 1)
                .findFirst()
                .orElseThrow());
        assertCliente(segundo, recuperados.stream()
                .filter(cliente -> cliente.getId() == 2)
                .findFirst()
                .orElseThrow());
    }

    private static void assertCliente(Cliente esperado, Cliente actual) {
        assertAll(
                () -> assertEquals(esperado.getId(), actual.getId()),
                () -> assertEquals(esperado.getNombre(), actual.getNombre()),
                () -> assertEquals(esperado.getTelefono(), actual.getTelefono()),
                () -> assertEquals(esperado.getMatricula(), actual.getMatricula())
        );
    }
}
