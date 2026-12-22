package ec.indoamerica.bodega;

import java.util.*;

/** Compara altura y tiempo de 10 000 búsquedas en ABB y AVL. */
public class Experimento {
    private static long sumidero;           // evita que la JVM descarte las búsquedas

    static double medir(ArbolABB<Integer> a, int n) {
        Random r = new Random(7);
        long t = System.nanoTime();
        for (int i = 0; i < 10_000; i++) sumidero += a.buscar(1 + r.nextInt(n));
        return (System.nanoTime() - t) / 1e6;
    }

    public static void main(String[] args) {
        System.out.println("n     | orden       | altura ABB | altura AVL | ms ABB | ms AVL");
        for (int n : new int[]{1000, 5000, 20000}) {
            for (String orden : new String[]{"correlativo", "aleatorio"}) {
                List<Integer> claves = new ArrayList<>();
                for (int i = 1; i <= n; i++) claves.add(i);
                if (orden.equals("aleatorio")) Collections.shuffle(claves, new Random(42));
                ArbolABB<Integer> abb = new ArbolABB<>();
                ArbolAVL<Integer> avl = new ArbolAVL<>();
                for (int c : claves) { abb.insertar(c, c); avl.insertar(c, c); }
                if (!abb.esABB() || !avl.esAVL()) throw new IllegalStateException("Invariante rota");
                medir(abb, n); medir(avl, n);       // calentamiento
                System.out.printf("%-5d | %-11s | %10d | %10d | %6.1f | %6.1f%n",
                        n, orden, abb.altura(), avl.altura(), medir(abb, n), medir(avl, n));
            }
        }
    }
}
