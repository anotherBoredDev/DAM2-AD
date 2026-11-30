package es.iesluisbraille.accesodatos.consola;

import es.iesluisbraille.accesodatos.migracion.MigracionCsvToJson;
import es.iesluisbraille.accesodatos.migracion.ResultadoMigracion;

public class AsistenteMigracionCsvJson {
    private final LectorConsola lectorConsola;
    private final MigracionCsvToJson migracionCsvToJson;

    public AsistenteMigracionCsvJson(
            LectorConsola lectorConsola,
            MigracionCsvToJson migracionCsvToJson
    ) {
        this.lectorConsola = lectorConsola;
        this.migracionCsvToJson = migracionCsvToJson;
    }

    public void ejecutar() {
        if (!migracionCsvToJson.necesitaMigracion() || !preguntarSiMigrar()) {
            return;
        }

        String directorioCsv = lectorConsola.leerCadena("Directorio de los datos CSV");
        ResultadoMigracion resultado = migracionCsvToJson.migrar(directorioCsv);

        System.out.println("Clientes migrados: " + resultado.clientesMigrados());
        System.out.println("Pagos migrados: " + resultado.pagosMigrados());
    }

    private boolean preguntarSiMigrar() {
        String respuesta = lectorConsola.leerCadena(
                "¿Desea realizar una migración de CSV a JSON? (s/n)"
        );

        while (!respuesta.equalsIgnoreCase("s") && !respuesta.equalsIgnoreCase("n")) {
            respuesta = lectorConsola.leerCadena(
                    "¿Desea realizar una migración de CSV a JSON? (s/n)"
            );
        }

        return respuesta.equalsIgnoreCase("s");
    }
}
