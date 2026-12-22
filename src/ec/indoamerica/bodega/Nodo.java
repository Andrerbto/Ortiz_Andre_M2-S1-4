package ec.indoamerica.bodega;

/** Nodo compartido por ABB y AVL (la altura solo la usa el AVL). */
class Nodo<V> {
    int clave, altura = 1;
    V valor;
    Nodo<V> izq, der;
    Nodo(int clave, V valor) { this.clave = clave; this.valor = valor; }
}
