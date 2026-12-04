package es.iesluisbraille.accesodatos.jardin.bloque03;

import es.iesluisbraille.accesodatos.Arbol;

import java.sql.*;

public class Main {
    public static void main(String[] args) {
        /*
            Voy a utilizar SQLite, por lo que no harán falta credenciales de acceso.
            En caso de utilizar MySQL u otra base de datos que sí necesite credenciales, es mejor configurarlas
            para conseguirlas mediante argumentos, variables de entorno o ficheros .env para no exponer secretos
            y evitar que cualquier persona que obtenga acceso al código pueda acceder a la base de datos
            con dichas credenciales.
        */

        // Ejemplo de MySQL en lugar de SQLite (JARDIN_MYSQL_URL=jdbc:mysql://localhost:3306/ra2_botanico)
        //String url = System.getenv("JARDIN_MYSQL_URL");
        //String usuario = System.getenv("JARDIN_MYSQL_USER");
        //String clave = System.getenv("JARDIN_MYSQL_PASSWORD");

        try (Connection conexion = DriverManager.getConnection("jdbc:sqlite:botanico.sqlite");
             Statement sentencia = conexion.createStatement()) {
            // Habilitar las claves foráneas porque SQLite las desactiva por defecto.
            sentencia.execute("PRAGMA foreign_keys = ON");

            // --- Consulta sencilla: Árboles adultos ---
            try (ResultSet filas = sentencia.executeQuery(
                    "SELECT id, nombre, especie, edad FROM arbol WHERE edad >= 20 ORDER BY edad LIMIT 10")) {
                System.out.println("--- Consulta 1: Sencilla ---");
                while (filas.next()) {
                    int id = filas.getInt("id");
                    String nombre = filas.getString("nombre");
                    String especie = filas.getString(3);
                    int edad = filas.getInt("edad");

                    System.out.printf("%d | %s | %s | %d años%n",
                            id, nombre, especie, edad);
                }
                System.out.println();
            }

            // --- JOIN: ¿en qué parcela está cada árbol? ---
            try (ResultSet filas = sentencia.executeQuery("""
                    SELECT a.id, a.nombre, p.nombre AS nombre_parcela
                    FROM arbol a
                    JOIN parcela p ON a.parcela_id = p.id
                    ORDER BY a.id
                    LIMIT 10
                    """)) {
                System.out.println("--- Consulta 2: JOIN ---");
                while (filas.next()) {
                    int id = filas.getInt("id");
                    String nombre = filas.getString("nombre");
                    String nombreParcela = filas.getString("nombre_parcela");

                    System.out.printf("%d | %s | %s%n",
                            id, nombre, nombreParcela);
                }
                System.out.println();
            }

            // --- GROUP BY y HAVING: especies abundantes ---
            try (ResultSet filas = sentencia.executeQuery("""
                    SELECT especie, count(*) as cantidad
                    FROM arbol
                    GROUP BY especie
                    HAVING count(*) >= 100
                    ORDER BY cantidad DESC, especie
                    """)) {
                System.out.println("--- Consulta 3: GROUP BY y HAVING ---");
                while (filas.next()) {
                    String especie = filas.getString("especie");
                    int cantidad = filas.getInt("cantidad");

                    System.out.printf("%s| %d%n",
                            especie, cantidad);
                }
                System.out.println();
            }

            // --- Subconsulta: árboles por encima de la media ---
            try (ResultSet filas = sentencia.executeQuery("""
                    SELECT id, nombre, altura
                    FROM arbol
                    WHERE altura > (select avg(altura) FROM arbol)
                    ORDER BY altura DESC, id
                    LIMIT 10
                    """)) {
                System.out.println("--- Consulta 4: Subconsulta ---");
                while (filas.next()) {
                    int id = filas.getInt("id");
                    String nombre = filas.getString("nombre");
                    double altura = filas.getDouble("altura");


                    System.out.printf("%d | %s | %.2f m%n",
                            id, nombre, altura);
                }
                System.out.println();
            }

            // --- De una fila a un objeto Árbol ---
            System.out.println("--- Consulta 5: Subconsulta ---");
            Arbol a = buscarArbol(conexion);
            if (a != null) {
                System.out.println(a);
            } else {
                System.out.println("No se ha encontrado el árbol");
            }
            System.out.println();
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    private static Arbol buscarArbol(Connection conexion) throws SQLException {
        try (Statement sentencia = conexion.createStatement()) {
            try (ResultSet fila = sentencia.executeQuery("""
                    SELECT id, nombre, especie, edad, altura
                    FROM arbol
                    WHERE id = 4
                    """)) {
                if (fila.next()) {
                    int id = fila.getInt("id");
                    String nombre = fila.getString("nombre");
                    String especie = fila.getString("especie");
                    int edad = fila.getInt("edad");
                    double altura = fila.getDouble("altura");

                    return new Arbol(id, nombre, especie, edad, altura);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }

        return null;
    }
}
