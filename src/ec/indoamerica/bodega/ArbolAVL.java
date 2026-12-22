package ec.indoamerica.bodega;

/** AVL: hereda búsqueda y recorridos del ABB; redefine inserción y eliminación. */
public class ArbolAVL<V> extends ArbolABB<V> {
    private int rotaciones;                 // rotaciones simples (doble = 2)

    private int h(Nodo<V> n) { return n == null ? 0 : n.altura; }
    private int fe(Nodo<V> n) { return h(n.izq) - h(n.der); }
    private void actualizar(Nodo<V> n) { n.altura = 1 + Math.max(h(n.izq), h(n.der)); }

    private Nodo<V> rotarDerecha(Nodo<V> y) {
        Nodo<V> x = y.izq;
        y.izq = x.der;
        x.der = y;
        actualizar(y);                      // primero el que quedó abajo
        actualizar(x);
        rotaciones++;
        return x;
    }
    private Nodo<V> rotarIzquierda(Nodo<V> x) {
        Nodo<V> y = x.der;
        x.der = y.izq;
        y.izq = x;
        actualizar(x);
        actualizar(y);
        rotaciones++;
        return y;
    }
    private Nodo<V> balancear(Nodo<V> n) {
        actualizar(n);
        if (fe(n) > 1) {
            if (fe(n.izq) < 0) n.izq = rotarIzquierda(n.izq);   // LR
            return rotarDerecha(n);                             // LL
        }
        if (fe(n) < -1) {
            if (fe(n.der) > 0) n.der = rotarDerecha(n.der);     // RL
            return rotarIzquierda(n);                           // RR
        }
        return n;
    }

    @Override public boolean insertar(int clave, V valor) {
        int antes = tamanio;
        raiz = insertar(raiz, clave, valor);
        return tamanio > antes;
    }
    private Nodo<V> insertar(Nodo<V> n, int clave, V valor) {
        if (n == null) { tamanio++; return new Nodo<>(clave, valor); }
        if (clave < n.clave) n.izq = insertar(n.izq, clave, valor);
        else if (clave > n.clave) n.der = insertar(n.der, clave, valor);
        else return n;
        return balancear(n);
    }

    @Override public boolean eliminar(int clave) {
        int antes = tamanio;
        raiz = eliminar(raiz, clave);
        return tamanio < antes;
    }
    private Nodo<V> eliminar(Nodo<V> n, int clave) {
        if (n == null) return null;
        if (clave < n.clave) n.izq = eliminar(n.izq, clave);
        else if (clave > n.clave) n.der = eliminar(n.der, clave);
        else {
            if (n.izq == null || n.der == null) {
                tamanio--;
                return n.izq != null ? n.izq : n.der;
            }
            Nodo<V> s = n.der;
            while (s.izq != null) s = s.izq;
            n.clave = s.clave;
            n.valor = s.valor;
            n.der = eliminar(n.der, s.clave);
        }
        return balancear(n);
    }

    /** Comprueba orden, alturas almacenadas y |FE| <= 1. */
    public boolean esAVL() { return esABB() && verificar(raiz) >= 0; }
    private int verificar(Nodo<V> n) {
        if (n == null) return 0;
        int i = verificar(n.izq), d = verificar(n.der);
        if (i < 0 || d < 0 || Math.abs(i - d) > 1 || n.altura != 1 + Math.max(i, d)) return -1;
        return n.altura;
    }
    public int rotaciones() { return rotaciones; }
}
