package ec.indoamerica.bodega;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Índices AVL de insumos y donantes. */
public class Bodega {
    final ArbolAVL<Producto> insumos = new ArbolAVL<>();
    final ArbolAVL<String> donantes = new ArbolAVL<>();

    public void registrar(Producto p) {
        if (!insumos.insertar(p.getCodigo(), p))
            throw new IllegalArgumentException("Código duplicado: " + p.getCodigo());
    }
    public Producto consultar(int codigo) {
        Producto p = insumos.buscar(codigo);
        if (p == null) throw new NoSuchElementException("No existe el código " + codigo);
        return p;
    }
    public void darDeBaja(int codigo) {
        consultar(codigo);
        insumos.eliminar(codigo);
    }
    public String registrarDonante(int codigo) {
        if (codigo <= 0) throw new IllegalArgumentException("El código debe ser positivo");
        String alias = String.format("DON-%04d", codigo);
        if (!donantes.insertar(codigo, alias))
            throw new IllegalArgumentException("Donante ya registrado: " + alias);
        return alias;
    }
    /** Carga el CSV; las filas inválidas se omiten y se informan. */
    public List<String> cargar(Path archivo) throws IOException {
        List<String> errores = new ArrayList<>();
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        for (int i = 1; i < lineas.size(); i++) {
            try {
                String[] c = lineas.get(i).split(",", -1);
                if (c.length != 4) throw new IllegalArgumentException("se esperan 4 columnas");
                registrar(new Producto(Integer.parseInt(c[0].strip()), c[1], c[2],
                                       Integer.parseInt(c[3].strip())));
            } catch (IllegalArgumentException e) {
                errores.add("Línea " + (i + 1) + ": " + e.getMessage());
            }
        }
        return errores;
    }
}
