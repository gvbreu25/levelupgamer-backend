package cl.duoc.levelupgamer.dto;

import cl.duoc.levelupgamer.modelo.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class Datos {
    private Datos() {}

    public static final String CORREO =
            "(?i)^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$";

    public record ProductoIn(
            @NotBlank @Size(min = 3, max = 120) @Pattern(regexp = "[A-Za-z0-9_-]+") String id,
            @NotBlank @Size(max = 100) String name,
            @Size(max = 500) String description,
            @NotNull @Positive Long categoryId,
            @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal price,
            @NotNull @Min(0) Integer stock,
            @Min(0) Integer criticalStock,
            @Size(max = 500) @Pattern(regexp = "^$|^/images/[a-zA-Z0-9._-]+$|^https://[^\\s]+$")
                    String image,
            boolean offer) {}

    public record ProductoOut(
            String id,
            String name,
            String description,
            Long categoryId,
            String category,
            BigDecimal price,
            int stock,
            Integer criticalStock,
            String image,
            boolean offer,
            boolean critical) {
        public static ProductoOut de(Producto p) {
            return new ProductoOut(
                    p.id,
                    p.nombre,
                    p.descripcion,
                    p.categoria.id,
                    p.categoria.nombre,
                    p.precio,
                    p.stock,
                    p.stockCritico,
                    p.imagen,
                    p.oferta,
                    p.esCritico());
        }
    }

    public record CategoriaIn(@NotBlank @Size(max = 100) String name) {}

    public record CategoriaOut(Long id, String name) {
        public static CategoriaOut de(Categoria c) {
            return new CategoriaOut(c.id, c.nombre);
        }
    }

    public record UsuarioIn(
            @NotBlank @Pattern(regexp = "[0-9]{6,8}[0-9Kk]") String run,
            @NotBlank @Size(max = 50) String name,
            @NotBlank @Size(max = 100) String surname,
            @NotBlank @Email @Size(max = 100) @Pattern(regexp = CORREO) String email,
            @Size(min = 4, max = 10) String password,
            @PastOrPresent LocalDate birthDate,
            @NotNull Integer regionId,
            @NotNull Integer communeId,
            @NotBlank @Size(max = 300) String address,
            Rol role) {}

    public record UsuarioOut(
            Long id,
            String run,
            String name,
            String surname,
            String email,
            LocalDate birthDate,
            Integer regionId,
            Integer communeId,
            String address,
            Rol role) {
        public static UsuarioOut de(Usuario u) {
            return new UsuarioOut(
                    u.id,
                    u.run,
                    u.nombre,
                    u.apellidos,
                    u.correo,
                    u.fechaNacimiento,
                    u.regionId,
                    u.comunaId,
                    u.direccion,
                    u.rol);
        }
    }

    public record Login(
            @NotBlank @Email @Size(max = 100) @Pattern(regexp = CORREO) String email,
            @NotBlank @Size(min = 4, max = 10) String password) {}

    public record PedidoIn(
            @NotBlank @Size(max = 300) String address,
            @NotNull Integer regionId,
            @NotNull Integer communeId,
            @NotBlank @Pattern(regexp = "Domicilio|Retiro en tienda") String delivery,
            @NotEmpty @Size(max = 100) List<@NotNull @Valid Item> items) {}

    public record Item(
            @NotBlank @Size(max = 120) String productId,
            @NotNull @Min(1) @Max(1000) Integer quantity) {}

    public record DetalleOut(
            String productId, String name, BigDecimal price, int quantity, BigDecimal subtotal) {
        public static DetalleOut de(DetalleBoleta d) {
            return new DetalleOut(
                    d.producto.id, d.nombreProducto, d.precioUnitario, d.cantidad, d.subtotal);
        }
    }

    public record PedidoOut(
            Long id,
            Long userId,
            String customer,
            Instant createdAt,
            String address,
            Integer regionId,
            Integer communeId,
            String delivery,
            BigDecimal total,
            List<DetalleOut> items) {
        public static PedidoOut de(Boleta b) {
            return new PedidoOut(
                    b.id,
                    b.usuario.id,
                    b.usuario.nombre + " " + b.usuario.apellidos,
                    b.fecha,
                    b.direccion,
                    b.regionId,
                    b.comunaId,
                    b.entrega,
                    b.total,
                    b.detalles.stream().map(DetalleOut::de).toList());
        }
    }

    public record ContactoIn(
            @NotBlank @Size(max = 100) String name,
            @Email @Size(max = 100) @Pattern(regexp = "^$|" + CORREO) String email,
            @NotBlank @Size(max = 500) String message) {}
}
