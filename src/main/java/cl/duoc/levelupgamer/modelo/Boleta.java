package cl.duoc.levelupgamer.modelo;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "boleta")
public class Boleta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_id")
    public Usuario usuario;

    @Column(nullable = false)
    public Instant fecha = Instant.now();

    @Column(nullable = false, length = 300)
    public String direccion;

    @Column(nullable = false)
    public Integer regionId;

    @Column(nullable = false)
    public Integer comunaId;

    @Column(nullable = false, length = 60)
    public String entrega;

    @Column(nullable = false, precision = 20, scale = 2)
    public BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    public List<DetalleBoleta> detalles = new ArrayList<>();

    public void agregar(Producto p, int cantidad) {
        var d = new DetalleBoleta(this, p, cantidad);
        detalles.add(d);
        total = total.add(d.subtotal);
    }
}
