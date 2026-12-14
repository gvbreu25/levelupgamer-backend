package cl.duoc.levelupgamer.modelo;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "detalle_boleta")
public class DetalleBoleta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "boleta_id")
    public Boleta boleta;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "producto_id")
    public Producto producto;

    @Column(nullable = false, length = 100)
    public String nombreProducto;

    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal precioUnitario;

    @Column(nullable = false)
    public int cantidad;

    @Column(nullable = false, precision = 20, scale = 2)
    public BigDecimal subtotal;

    public DetalleBoleta() {}

    public DetalleBoleta(Boleta b, Producto p, int cantidad) {
        this.boleta = b;
        this.producto = p;
        this.nombreProducto = p.nombre;
        this.precioUnitario = p.precio;
        this.cantidad = cantidad;
        this.subtotal = p.precio.multiply(BigDecimal.valueOf(cantidad));
    }
}
