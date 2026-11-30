package es.iesluisbraille.accesodatos.consola;

import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LectorConsolaTest {
    @Test
    void vuelveAPedirEnteroHastaRecibirUnoDentroDelRango() {
        try (Scanner scanner = new Scanner(new StringReader("texto\n9\n3\n"))) {
            LectorConsola lector = new LectorConsola(scanner);

            assertEquals(3, lector.leerEnteroEnRango("Opción", 1, 5));
        }
    }

    @Test
    void leeCadenaNoVaciaYEliminaEspaciosExteriores() {
        try (Scanner scanner = new Scanner(new StringReader("   \n  Alicia  \n"))) {
            LectorConsola lector = new LectorConsola(scanner);

            assertEquals("Alicia", lector.leerCadena("Nombre"));
        }
    }

    @Test
    void aceptaComaDecimalYReintentaSiNoCoincideElNumeroDeDecimales() {
        try (Scanner scanner = new Scanner(new StringReader("12,3\n12,34\n"))) {
            LectorConsola lector = new LectorConsola(scanner);

            assertEquals(12.34f, lector.leerDecimal("Importe", 2), 0.001f);
        }
    }

    @Test
    void vuelveAPedirFechaHastaRecibirElFormatoEsperado() {
        try (Scanner scanner = new Scanner(new StringReader("fecha inválida\n29/02/2024\n"))) {
            LectorConsola lector = new LectorConsola(scanner);

            assertEquals(LocalDate.of(2024, 2, 29), lector.leerFecha("Fecha"));
        }
    }
}
