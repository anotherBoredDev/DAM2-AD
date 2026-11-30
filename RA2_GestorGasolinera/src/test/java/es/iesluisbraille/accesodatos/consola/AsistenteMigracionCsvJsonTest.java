package es.iesluisbraille.accesodatos.consola;

import es.iesluisbraille.accesodatos.almacenamiento.csv.ClienteCsvAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.csv.PagoCsvAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.json.ClienteJsonAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.json.PagoJsonAlmacenamiento;
import es.iesluisbraille.accesodatos.entidades.Cliente;
import es.iesluisbraille.accesodatos.entidades.Pago;
import es.iesluisbraille.accesodatos.migracion.MigracionCsvToJson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class AsistenteMigracionCsvJsonTest {
    @TempDir
    Path directorioTemporal;

    @Test
    void noSolicitaConfirmacionSiNoFaltaNingunDestino() {
        Path directorioDestino = directorioTemporal.resolve("destino-completo");
        new ClienteJsonAlmacenamiento(directorioDestino.toString()).guardarTodos(List.of());
        new PagoJsonAlmacenamiento(directorioDestino.toString()).guardarTodos(List.of());
        Scanner scanner = new Scanner("s\n" + directorioTemporal + "\n");
        AsistenteMigracionCsvJson asistente = new AsistenteMigracionCsvJson(
                new LectorConsola(scanner),
                new MigracionCsvToJson(directorioDestino.toString())
        );

        asistente.ejecutar();

        assertTrue(scanner.hasNextLine());
    }

    @Test
    void respetaLaDecisionDeNoMigrar() {
        Path directorioDestino = directorioTemporal.resolve("destino-vacio");
        MigracionCsvToJson migracion =
                new MigracionCsvToJson(directorioDestino.toString());
        AsistenteMigracionCsvJson asistente = new AsistenteMigracionCsvJson(
                new LectorConsola(new Scanner("n\n")),
                migracion
        );

        asistente.ejecutar();

        assertTrue(migracion.necesitaMigracion());
        assertFalse(directorioDestino.resolve("clientes.json").toFile().exists());
        assertFalse(directorioDestino.resolve("pagos.json").toFile().exists());
    }

    @Test
    void solicitaOrigenYEjecutaMigracionCuandoElUsuarioAcepta() {
        Path directorioCsv = directorioTemporal.resolve("origen-csv");
        Path directorioDestino = directorioTemporal.resolve("destino-json");
        new ClienteCsvAlmacenamiento(directorioCsv.toString()).guardarTodos(List.of(
                new Cliente(1, "Alicia", "600123456", "ABC123")
        ));
        new PagoCsvAlmacenamiento(directorioCsv.toString()).guardarTodos(List.of(
                new Pago(
                        1, 1, LocalDate.of(2025, 6, 14), 37.5f, 23.75f, "Gasolina 95"
                )
        ));
        MigracionCsvToJson migracion =
                new MigracionCsvToJson(directorioDestino.toString());
        String entrada = "s\n" + directorioCsv + "\n";
        AsistenteMigracionCsvJson asistente = new AsistenteMigracionCsvJson(
                new LectorConsola(new Scanner(entrada)),
                migracion
        );

        asistente.ejecutar();

        assertFalse(migracion.necesitaMigracion());
        assertEquals(1, new ClienteJsonAlmacenamiento(directorioDestino.toString())
                .obtenerTodos().size());
        assertEquals(1, new PagoJsonAlmacenamiento(directorioDestino.toString())
                .obtenerTodos().size());
    }
}
