package ec.indoamerica.bodega;

import java.util.*;

/** ABB iterativo: no desborda la pila aunque el árbol degenere. */
public class ArbolABB<V> {
    Nodo<V> raiz;
    int tamanio;

    /** @return false si la clave ya existe (se rechaza el duplicado). */
    public boolean insertar(int clave, V valor) {
        Nodo<V> padre = null, n = raiz;
        while (n != null) {
            if (clave == n.clave) return false;
            padre = n;
            n = clave < n.clave ? n.izq : n.der;
        }
        Nodo<V> nuevo = new Nodo<>(clave, valor);
        if (padre == null) raiz = nuevo;
        else if (clave < padre.clave) padre.izq = nuevo;
        else padre.der = nuevo;
        tamanio++;
        return true;
    }

    public V buscar(int clave) {
        Nodo<V> n = raiz;
        while (n != null && n.clave != clave) n = clave < n.clave ? n.izq : n.der;
        return n == null ? null : n.valor;
    }

    /** Tres casos: hoja, un hijo, dos hijos (sucesor inorden). */
    public boolean eliminar(int clave) {
        Nodo<V> padre = null, n = raiz;
        while (n != null && n.clave != clave) {
            padre = n;
            n = clave < n.clave ? n.izq : n.der;
        }
        if (n == null) return false;
        if (n.izq != null && n.der != null) {
            Nodo<V> ps = n, s = n.der;
            while (s.izq != null) { ps = s; s = s.izq; }
            n.clave = s.clave;
            n.valor = s.valor;
            padre = ps;
            n = s;
        }
        Nodo<V> hijo = n.izq != null ? n.izq : n.der;
        if (padre == null) raiz = hijo;
        else if (padre.izq == n) padre.izq = hijo;
        else padre.der = hijo;
        tamanio--;
        return true;
    }

    public List<V> inorden() {
        List<V> r = new ArrayList<>();
        Deque<Nodo<V>> pila = new ArrayDeque<>();
        Nodo<V> n = raiz;
        while (n != null || !pila.isEmpty()) {
            while (n != null) { pila.push(n); n = n.izq; }
            n = pila.pop();
            r.add(n.valor);
            n = n.der;
        }
        return r;
    }

    public List<Integer> preorden() {
        List<Integer> r = new ArrayList<>();
        Deque<Nodo<V>> pila = new ArrayDeque<>();
        if (raiz != null) pila.push(raiz);
        while (!pila.isEmpty()) {
            Nodo<V> n = pila.pop();
            r.add(n.clave);
            if (n.der != null) pila.push(n.der);
            if (n.izq != null) pila.push(n.izq);
        }
        return r;
    }

    public List<Integer> postorden() {
        LinkedList<Integer> r = new LinkedList<>();
        Deque<Nodo<V>> pila = new ArrayDeque<>();
        if (raiz != null) pila.push(raiz);
        while (!pila.isEmpty()) {
            Nodo<V> n = pila.pop();
            r.addFirst(n.clave);
            if (n.izq != null) pila.push(n.izq);
            if (n.der != null) pila.push(n.der);
        }
        return r;
    }

    public List<Integer> porNiveles() {
        List<Integer> r = new ArrayList<>();
        Queue<Nodo<V>> cola = new ArrayDeque<>();
        if (raiz != null) cola.add(raiz);
        while (!cola.isEmpty()) {
            Nodo<V> n = cola.poll();
            r.add(n.clave);
            if (n.izq != null) cola.add(n.izq);
            if (n.der != null) cola.add(n.der);
        }
        return r;
    }

    /** Altura en nodos (vacío = 0), calculada por niveles. */
    public int altura() {
        int h = 0;
        List<Nodo<V>> nivel = raiz == null ? List.of() : List.of(raiz);
        while (!nivel.isEmpty()) {
            h++;
            List<Nodo<V>> sig = new ArrayList<>();
            for (Nodo<V> n : nivel) {
                if (n.izq != null) sig.add(n.izq);
                if (n.der != null) sig.add(n.der);
            }
            nivel = sig;
        }
        return h;
    }

    private record Rango<V>(Nodo<V> n, long min, long max) { }

    /** Verifica la propiedad de orden transmitiendo límites a cada subárbol. */
    public boolean esABB() {
        Deque<Rango<V>> pila = new ArrayDeque<>();
        if (raiz != null) pila.push(new Rango<>(raiz, Long.MIN_VALUE, Long.MAX_VALUE));
        while (!pila.isEmpty()) {
            Rango<V> r = pila.pop();
            Nodo<V> n = r.n();
            if (n.clave <= r.min() || n.clave >= r.max()) return false;
            if (n.izq != null) pila.push(new Rango<>(n.izq, r.min(), n.clave));
            if (n.der != null) pila.push(new Rango<>(n.der, n.clave, r.max()));
        }
        return true;
    }

    public int tamanio() { return tamanio; }
}
