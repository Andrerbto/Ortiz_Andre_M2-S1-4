package ec.indoamerica.bodega;

/** Víver o insumo de la bodega (datos simulados). */
public class Producto {
    private final int codigo;           // clave del árbol: inmutable
    private final String nombre, categoria;
    private int stock;

    public Producto(int codigo, String nombre, String categoria, int stock) {
        if (codigo <= 0) throw new IllegalArgumentException("El código debe ser positivo");
        if (nombre == null || nombre.isBlank() || categoria == null || categoria.isBlank())
            throw new IllegalArgumentException("Nombre y categoría son obligatorios");
        if (stock < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
        this.codigo = codigo;
        this.nombre = nombre.strip();
        this.categoria = categoria.strip();
        this.stock = stock;
    }
    public int getCodigo() { return codigo; }
    public int getStock() { return stock; }

    /** Ingreso (delta positivo) o despacho (negativo) sin permitir stock negativo. */
    public void ajustarStock(int delta) {
        long nuevo = (long) stock + delta;
        if (nuevo < 0 || nuevo > Integer.MAX_VALUE)
            throw new IllegalStateException("Ajuste inválido; stock actual: " + stock);
        stock = (int) nuevo;
    }
    @Override public String toString() {
        return codigo + " " + nombre + " [" + categoria + "] x" + stock;
    }
}
