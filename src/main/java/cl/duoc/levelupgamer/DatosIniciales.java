package cl.duoc.levelupgamer;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.modelo.*;
import cl.duoc.levelupgamer.repositorio.*;
import cl.duoc.levelupgamer.servicio.UsuarioService;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.boot.*;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Component
public class DatosIniciales implements ApplicationRunner {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final UsuarioService cuentas;
    private final ObjectMapper mapper;
    private final Environment env;

    public DatosIniciales(
            CategoriaRepository c,
            ProductoRepository p,
            UsuarioRepository u,
            UsuarioService s,
            ObjectMapper m,
            Environment e) {
        categorias = c;
        productos = p;
        usuarios = u;
        cuentas = s;
        mapper = m;
        env = e;
    }

    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        if (categorias.count() == 0 && productos.count() == 0) {
            List<Inicial> datos;
            try (var in = new ClassPathResource("catalogo.json").getInputStream()) {
                datos = mapper.readValue(in, new TypeReference<List<Inicial>>() {});
            }
            Map<String, Categoria> cats = new LinkedHashMap<>();
            for (Inicial d : datos) {
                Categoria c =
                        cats.computeIfAbsent(d.category(), n -> categorias.save(new Categoria(n)));
                Producto p = new Producto(d.id());
                p.nombre = d.name();
                p.categoria = c;
                p.precio = d.price();
                p.stock = d.stock();
                p.stockCritico = d.criticalStock();
                p.imagen = d.image();
                p.oferta = d.offer();
                p.descripcion = d.description();
                productos.save(p);
            }
        }
        cuenta(
                "admin.levelup@duoc.cl",
                "Administración",
                "100000016",
                Rol.ADMINISTRADOR,
                "app.demo.admin-password");
        cuenta(
                "ventas.levelup@duoc.cl",
                "Ventas",
                "100000024",
                Rol.VENDEDOR,
                "app.demo.vendor-password");
        cuenta(
                "cliente.levelup@gmail.com",
                "Cliente",
                "100000032",
                Rol.CLIENTE,
                "app.demo.client-password");
    }

    private void cuenta(String email, String nombre, String run, Rol rol, String prop) {
        String p = env.getProperty(prop, "");
        if (p.isBlank() || usuarios.findByCorreoIgnoreCase(email).isPresent()) return;
        if (p.length() < 4 || p.length() > 10)
            throw new IllegalStateException(
                    "Las claves demo deben tener entre 4 y 10 caracteres según el anexo.");
        cuentas.crear(
                new UsuarioIn(
                        run,
                        nombre,
                        "Demo",
                        email,
                        p,
                        null,
                        1000,
                        1001,
                        "Dirección de demostración",
                        rol));
    }

    record Inicial(
            String id,
            String name,
            String category,
            BigDecimal price,
            int stock,
            Integer criticalStock,
            String image,
            boolean offer,
            String description) {}
}
