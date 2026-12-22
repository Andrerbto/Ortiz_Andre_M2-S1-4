package ec.indoamerica.bodega;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/** Menú de consola: punto de entrada único. */
public class Main {
    private static final Scanner IN = new Scanner(System.in, "UTF-8");

    private static String texto(String m) {
        System.out.print(m + ": ");
        return IN.nextLine().strip();
    }
    private static int entero(String m) {
        while (true) {
            try { return Integer.parseInt(texto(m)); }
            catch (NumberFormatException e) { System.out.println("Error: ingrese un número entero."); }
        }
    }

    public static void main(String[] args) {
        Bodega b = new Bodega();
        try {
            b.cargar(Path.of(args.length > 0 ? args[0] : "datos/productos.csv"))
             .forEach(System.out::println);
        } catch (IOException e) {
            System.out.println("Aviso: no se pudo leer el CSV; se inicia vacío.");
        }
        for (int i = 1; i <= 5000; i++) b.registrarDonante(i);
        System.out.println("Cargados " + b.insumos.tamanio() + " insumos y "
                + b.donantes.tamanio() + " donantes simulados.");
        try {
            while (true) {
                System.out.println("\n1 Registrar  2 Buscar  3 Ajustar stock  4 Dar de baja  5 Listar\n"
                        + "6 Registrar donante  7 Buscar donante  8 Estado de índices  9 ABB vs AVL  0 Salir");
                String op = texto("Opción");
                try {
                    switch (op) {
                        case "1" -> {
                            b.registrar(new Producto(entero("Código"), texto("Nombre"),
                                    texto("Categoría"), entero("Stock")));
                            System.out.println("Registrado.");
                        }
                        case "2" -> System.out.println(b.consultar(entero("Código")));
                        case "3" -> {
                            Producto p = b.consultar(entero("Código"));
                            p.ajustarStock(entero("Cantidad (+ ingreso, - despacho)"));
                            System.out.println(p);
                        }
                        case "4" -> { b.darDeBaja(entero("Código")); System.out.println("Dado de baja."); }
                        case "5" -> b.insumos.inorden().forEach(System.out::println);
                        case "6" -> System.out.println("Registrado " + b.registrarDonante(entero("Número")));
                        case "7" -> {
                            String d = b.donantes.buscar(entero("Número"));
                            System.out.println(d == null ? "Donante no encontrado." : d);
                        }
                        case "8" -> System.out.printf(
                                "Insumos: n=%d altura=%d AVL=%b%nDonantes: n=%d altura=%d AVL=%b%n",
                                b.insumos.tamanio(), b.insumos.altura(), b.insumos.esAVL(),
                                b.donantes.tamanio(), b.donantes.altura(), b.donantes.esAVL());
                        case "9" -> Experimento.main(args);
                        case "0" -> { return; }
                        default -> System.out.println("Opción no válida.");
                    }
                } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
                    if (!IN.hasNextLine()) return;
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada finalizada.");
        }
    }
}
