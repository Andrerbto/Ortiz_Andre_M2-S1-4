package ec.indoamerica.bodega;

import java.nio.file.*;
import java.util.*;

/** Casos de prueba automatizados: normales, límite y de error. */
public class Pruebas {
    private static int ok, total;

    static void caso(String tipo, String nombre, String esperado, java.util.concurrent.Callable<Object> f) {
        String real;
        try { real = String.valueOf(f.call()); }
        catch (Exception e) { real = e.getClass().getSimpleName(); }
        boolean pasa = real.equals(esperado);
        total++;
        if (pasa) ok++;
        System.out.printf("CP%02d|%s|%s|%s|%s|%s%n", total, tipo, nombre, esperado, real,
                pasa ? "PASA" : "FALLA");
    }
    static <T extends ArbolABB<Integer>> T de(T a, int... claves) {
        for (int c : claves) a.insertar(c, c);
        return a;
    }

    public static void main(String[] args) throws Exception {
        int[][] rot = {{30,20,10},{10,20,30},{30,10,20},{10,30,20}};
        String[] nom = {"LL", "RR", "LR", "RL"};
        for (int i = 0; i < 4; i++) {
            int[] k = rot[i];
            caso("Normal", "Rotación " + nom[i], "[20, 10, 30]", () -> de(new ArbolAVL<>(), k).porNiveles());
        }
        caso("Normal", "Eliminar hoja, un hijo y raíz", "[60, 30, 70, 35, 80]", () -> {
            var a = de(new ArbolABB<>(), 50,30,70,20,40,60,80,35);
            a.eliminar(20); a.eliminar(40); a.eliminar(50);
            return a.porNiveles();
        });
        caso("Normal", "Eliminación AVL rebalancea", "true [30, 20, 40]", () -> {
            var a = de(new ArbolAVL<>(), 20,10,30,40);
            a.eliminar(10);
            return a.esAVL() + " " + a.porNiveles();
        });
        caso("Límite", "Árbol vacío", "0 null false", () -> {
            var a = new ArbolAVL<Integer>();
            return a.altura() + " " + a.buscar(1) + " " + a.eliminar(1);
        });
        caso("Límite", "1000 claves correlativas", "1000 10 true", () -> {
            var b = new ArbolABB<Integer>(); var v = new ArbolAVL<Integer>();
            for (int i = 1; i <= 1000; i++) { b.insertar(i, i); v.insertar(i, i); }
            return b.altura() + " " + v.altura() + " " + v.esAVL();
        });
        caso("Límite", "Despachar todo el stock", "0", () -> {
            var p = new Producto(1, "Arroz", "Granos", 5);
            p.ajustarStock(-5);
            return p.getStock();
        });
        caso("Error", "Código duplicado", "IllegalArgumentException", () -> {
            var b = new Bodega();
            b.registrar(new Producto(1, "A", "B", 1));
            b.registrar(new Producto(1, "C", "D", 1));
            return "aceptado";
        });
        caso("Error", "Código no positivo", "IllegalArgumentException",
                () -> new Producto(0, "A", "B", 1));
        caso("Error", "Stock insuficiente", "IllegalStateException", () -> {
            new Producto(1, "A", "B", 2).ajustarStock(-3);
            return "aceptado";
        });
        caso("Error", "Consultar código inexistente", "NoSuchElementException",
                () -> new Bodega().consultar(99));
        caso("Error", "CSV con filas defectuosas", "1 cargado, 3 rechazados", () -> {
            Path t = Files.createTempFile("p", ".csv");
            Files.writeString(t, "codigo,nombre,categoria,stock\n1,A,B,2\nx,A,B,2\n2,A\n1,A,B,2\n");
            var b = new Bodega();
            int errores = b.cargar(t).size();
            Files.delete(t);
            return b.insumos.tamanio() + " cargado, " + errores + " rechazados";
        });
        System.out.println("RESULTADO: " + ok + "/" + total);
        if (ok != total) System.exit(1);
    }
}
