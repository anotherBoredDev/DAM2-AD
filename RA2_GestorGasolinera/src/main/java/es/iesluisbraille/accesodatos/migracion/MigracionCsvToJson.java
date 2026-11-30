package es.iesluisbraille.accesodatos.migracion;

import es.iesluisbraille.accesodatos.almacenamiento.csv.ClienteCsvAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.csv.PagoCsvAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.json.ClienteJsonAlmacenamiento;
import es.iesluisbraille.accesodatos.almacenamiento.json.PagoJsonAlmacenamiento;
import es.iesluisbraille.accesodatos.entidades.Cliente;
import es.iesluisbraille.accesodatos.entidades.Pago;

import java.util.Collection;

public class MigracionCsvToJson {
    private final ClienteJsonAlmacenamiento clienteJsonAlmacenamiento;
    private final PagoJsonAlmacenamiento pagoJsonAlmacenamiento;

    public MigracionCsvToJson(String directorioDestino) {
        this.clienteJsonAlmacenamiento = new ClienteJsonAlmacenamiento(directorioDestino);
        this.pagoJsonAlmacenamiento = new PagoJsonAlmacenamiento(directorioDestino);
    }

    public boolean necesitaMigracion() {
        return !clienteJsonAlmacenamiento.existeFichero()
                || !pagoJsonAlmacenamiento.existeFichero();
    }

    public ResultadoMigracion migrar(String directorioCsv) {
        int clientesMigrados = migrarClientes(directorioCsv);
        int pagosMigrados = migrarPagos(directorioCsv);

        return new ResultadoMigracion(clientesMigrados, pagosMigrados);
    }

    private int migrarClientes(String directorioCsv) {
        if (clienteJsonAlmacenamiento.existeFichero()) {
            return 0;
        }

        Collection<Cliente> clientesParaMigrar =
                new ClienteCsvAlmacenamiento(directorioCsv).obtenerTodos();
        clienteJsonAlmacenamiento.guardarTodos(clientesParaMigrar);
        return clientesParaMigrar.size();
    }

    private int migrarPagos(String directorioCsv) {
        if (pagoJsonAlmacenamiento.existeFichero()) {
            return 0;
        }

        Collection<Pago> pagosParaMigrar =
                new PagoCsvAlmacenamiento(directorioCsv).obtenerTodos();
        pagoJsonAlmacenamiento.guardarTodos(pagosParaMigrar);
        return pagosParaMigrar.size();
    }
}
