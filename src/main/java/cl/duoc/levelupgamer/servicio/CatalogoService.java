package cl.duoc.levelupgamer.servicio;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.modelo.*;
import cl.duoc.levelupgamer.repositorio.*;

import jakarta.persistence.EntityManager;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional
public class CatalogoService {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final EntityManager em;

    public CatalogoService(ProductoRepository p, CategoriaRepository c, EntityManager em) {
        productos = p;
        categorias = c;
        this.em = em;
    }

    @Transactional(readOnly = true)
    public List<ProductoOut> listar() {
        return productos.findByActivoTrueOrderByIdAsc().stream().map(ProductoOut::de).toList();
    }

    @Transactional(readOnly = true)
    public ProductoOut obtener(String id) {
        return ProductoOut.de(
                productos
                        .findByIdAndActivoTrue(codigo(id))
                        .orElseThrow(() -> noExiste("Producto")));
    }

    public ProductoOut crear(ProductoIn d) {
        if (d.id() == null || d.id().isBlank()) throw Validacion.error("El código es obligatorio.");
        String id = codigo(d.id());
        if (productos.existsById(id)) throw conflicto("Código ya registrado.");
        Producto p = new Producto(id);
        copiar(p, d);
        em.persist(p);
        em.flush();
        return ProductoOut.de(p);
    }

    public ProductoOut editar(String id, ProductoIn d) {
        if (d.id() != null && !codigo(id).equals(codigo(d.id())))
            throw Validacion.error("El código no se puede cambiar.");
        Producto p = bloquear(id);
        copiar(p, d);
        return ProductoOut.de(p);
    }

    public void retirar(String id) {
        bloquear(id).desactivar();
    }

    private Producto bloquear(String id) {
        return productos.bloquear(codigo(id)).orElseThrow(() -> noExiste("Producto"));
    }

    private void copiar(Producto p, ProductoIn d) {
        p.nombre = d.name().strip();
        p.descripcion = d.description();
        p.categoria = categoria(d.categoryId());
        p.precio = d.price();
        p.stock = d.stock();
        p.stockCritico = d.criticalStock();
        p.imagen = d.image();
        p.oferta = d.offer();
    }

    @Transactional(readOnly = true)
    public List<CategoriaOut> categorias() {
        return categorias.findByActivaTrueOrderByNombreAsc().stream()
                .map(CategoriaOut::de)
                .toList();
    }

    public CategoriaOut crearCategoria(CategoriaIn d) {
        String n = d.name().strip();
        if (categorias.existsByNombreIgnoreCase(n)) throw conflicto("Categoría ya registrada.");
        return CategoriaOut.de(categorias.save(new Categoria(n)));
    }

    public CategoriaOut editarCategoria(Long id, CategoriaIn d) {
        Categoria c = categoria(id);
        String n = d.name().strip();
        if (!c.nombre.equalsIgnoreCase(n) && categorias.existsByNombreIgnoreCase(n))
            throw conflicto("Categoría ya registrada.");
        c.nombre = n;
        return CategoriaOut.de(c);
    }

    public void retirarCategoria(Long id) {
        Categoria c = categoria(id);
        if (productos.existsByCategoriaIdAndActivoTrue(id))
            throw conflicto("La categoría contiene productos activos.");
        c.activa = false;
    }

    private Categoria categoria(Long id) {
        return categorias
                .findById(id)
                .filter(c -> c.activa)
                .orElseThrow(() -> Validacion.error("Categoría inexistente o inactiva."));
    }

    static String codigo(String id) {
        return id.strip().toUpperCase(Locale.ROOT);
    }

    static ResponseStatusException conflicto(String m) {
        return new ResponseStatusException(HttpStatus.CONFLICT, m);
    }

    static ResponseStatusException noExiste(String m) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, m + " no encontrado.");
    }
}
