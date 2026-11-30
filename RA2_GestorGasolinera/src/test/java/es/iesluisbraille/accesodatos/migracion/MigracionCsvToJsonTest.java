package es.iesluisbraille.accesodatos.migracion;

import es.iesluisbraille.accesodatos.almacenamiento.csv.ClienteCsvAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.csv.PagoCsvAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.json.ClienteJsonAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.json.PagoJsonAlmacenamiento;
import es.iesluisbraille.accesodatos.entidades.Cliente;
import es.iesluisbraille.accesodatos.entidades.Pago;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MigracionCsvToJsonTest {
    @TempDir
    Path directorioTemporal;

    @Test
    void migraDesdeOrigenCsvAlDestinoConfigurado() {
        Path directorioCsv = directorioTemporal.resolve("csv-origen");
        Path directorioJson = directorioTemporal.resolve("json-destino");
        List<Cliente> clientes = List.of(
                new Cliente(1, "Ana", "111", "AAA111"),
                new Cliente(2, "Luis", "222", "BBB222")
        );
        List<Pago> pagos = List.of(
                new Pago(1, 1, LocalDate.of(2025, 6, 14), 37.5f, 23.75f, "Gasolina 95")
        );
        prepararOrigenCsv(directorioCsv, clientes, pagos);
        MigracionCsvToJson migracion = new MigracionCsvToJson(directorioJson.toString());

        assertTrue(migracion.necesitaMigracion());
        ResultadoMigracion resultado = migracion.migrar(directorioCsv.toString());

        assertEquals(2, resultado.clientesMigrados());
        assertEquals(1, resultado.pagosMigrados());
        assertFalse(migracion.necesitaMigracion());
        assertEquals(2, new ClienteJsonAlmacenamiento(directorioJson.toString())
                .obtenerTodos().size());
        assertEquals(1, new PagoJsonAlmacenamiento(directorioJson.toString())
                .obtenerTodos().size());
        assertFalse(directorioCsv.resolve("clientes.json").toFile().exists());
        assertFalse(directorioCsv.resolve("pagos.json").toFile().exists());
    }

    @Test
    void migraSoloElJsonQueTodaviaNoExiste() {
        Path directorioCsv = directorioTemporal.resolve("csv-parcial");
        Path directorioJson = directorioTemporal.resolve("json-parcial");
        Cliente clienteExistente = new Cliente(8, "Conservado", "888", "OLD888");
        ClienteJsonAlmacenamiento almacenamientoCliente =
                new ClienteJsonAlmacenamiento(directorioJson.toString());
        almacenamientoCliente.guardarTodos(List.of(clienteExistente));
        prepararOrigenCsv(
                directorioCsv,
                List.of(new Cliente(1, "No debe reemplazar", "111", "NEW111")),
                List.of(new Pago(
                        1, 8, LocalDate.of(2025, 7, 1), 22.0f, 15.0f, "Diésel"
                ))
        );
        MigracionCsvToJson migracion = new MigracionCsvToJson(directorioJson.toString());

        assertTrue(migracion.necesitaMigracion());
        ResultadoMigracion resultado = migracion.migrar(directorioCsv.toString());

        assertEquals(0, resultado.clientesMigrados());
        assertEquals(1, resultado.pagosMigrados());
        List<Cliente> clientesGuardados = List.copyOf(
                new ClienteJsonAlmacenamiento(directorioJson.toString()).obtenerTodos()
        );
        assertEquals(1, clientesGuardados.size());
        assertEquals("Conservado", clientesGuardados.getFirst().getNombre());
        assertEquals(1, new PagoJsonAlmacenamiento(directorioJson.toString())
                .obtenerTodos().size());
        assertFalse(migracion.necesitaMigracion());
    }

    @Test
    void noModificaLosDatosCuandoAmbosDestinosYaExisten() {
        Path directorioJson = directorioTemporal.resolve("json-existente");
        ClienteJsonAlmacenamiento almacenamientoCliente =
                new ClienteJsonAlmacenamiento(directorioJson.toString());
        PagoJsonAlmacenamiento almacenamientoPago =
                new PagoJsonAlmacenamiento(directorioJson.toString());
        almacenamientoCliente.guardarTodos(List.of(
                new Cliente(5, "Cliente existente", "555", "EXI555")
        ));
        almacenamientoPago.guardarTodos(List.of(
                new Pago(9, 5, LocalDate.of(2025, 8, 1), 19.5f, 12.5f, "Diésel")
        ));
        MigracionCsvToJson migracion = new MigracionCsvToJson(directorioJson.toString());

        assertFalse(migracion.necesitaMigracion());
        ResultadoMigracion resultado = migracion.migrar(
                directorioTemporal.resolve("origen-inexistente").toString()
        );

        assertEquals(0, resultado.clientesMigrados());
        assertEquals(0, resultado.pagosMigrados());
        assertEquals("Cliente existente", new ClienteJsonAlmacenamiento(
                directorioJson.toString()
        ).obtenerTodos().iterator().next().getNombre());
        assertEquals(1, new PagoJsonAlmacenamiento(directorioJson.toString())
                .obtenerTodos().size());
    }

    private static void prepararOrigenCsv(
            Path directorioCsv,
            List<Cliente> clientes,
            List<Pago> pagos
    ) {
        new ClienteCsvAlmacenamiento(directorioCsv.toString()).guardarTodos(clientes);
        new PagoCsvAlmacenamiento(directorioCsv.toString()).guardarTodos(pagos);
    }
}
