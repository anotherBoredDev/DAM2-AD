package es.iesluisbraille.accesodatos;

import es.iesluisbraille.accesodatos.almacenamiento.Almacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.json.ClienteJsonAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.json.PagoJsonAlmacenamiento;
import es.iesluisbraille.accesodatos.consola.AsistenteMigracionCsvJson;
import es.iesluisbraille.accesodatos.consola.LectorConsola;
import es.iesluisbraille.accesodatos.consola.MenuPrincipal;
import es.iesluisbraille.accesodatos.entidades.Cliente;
import es.iesluisbraille.accesodatos.entidades.Pago;
import es.iesluisbraille.accesodatos.gestores.ClienteGestor;
import es.iesluisbraille.accesodatos.gestores.PagoGestor;
import es.iesluisbraille.accesodatos.migracion.MigracionCsvToJson;

import java.util.Scanner;

public class Main {
    private static final String DIRECTORIO_ALMACENAMIENTO = "datos";

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            LectorConsola lectorConsola = new LectorConsola(scanner);

            Almacenamiento<Cliente> clienteAlmacenamiento =
                    new ClienteJsonAlmacenamiento(DIRECTORIO_ALMACENAMIENTO);
            Almacenamiento<Pago> pagoAlmacenamiento =
                    new PagoJsonAlmacenamiento(DIRECTORIO_ALMACENAMIENTO);

            MigracionCsvToJson migracionCsvToJson =
                    new MigracionCsvToJson(DIRECTORIO_ALMACENAMIENTO);
            AsistenteMigracionCsvJson asistenteMigracionCsvJson =
                    new AsistenteMigracionCsvJson(lectorConsola, migracionCsvToJson);
            asistenteMigracionCsvJson.ejecutar();

            ClienteGestor clienteGestor = new ClienteGestor(clienteAlmacenamiento);
            PagoGestor pagoGestor = new PagoGestor(pagoAlmacenamiento);

            MenuPrincipal menuPrincipal = new MenuPrincipal(
                    clienteGestor,
                    pagoGestor,
                    lectorConsola
            );
            menuPrincipal.iniciar();
        }
    }
}
