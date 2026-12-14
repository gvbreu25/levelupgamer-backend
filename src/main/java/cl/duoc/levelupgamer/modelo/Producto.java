package cl.duoc.levelupgamer.modelo;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @Column(length = 120)
    public String id;

    @Column(nullable = false, length = 100)
    public String nombre;

    @Column(length = 500)
    public String descripcion;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id")
    public Categoria categoria;

    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal precio;

    @Column(nullable = false)
    public int stock;

    public Integer stockCritico;

    @Column(length = 500)
    public String imagen;

    @Column(nullable = false)
    public boolean oferta;

    @Column(nullable = false)
    public boolean activo = true;

    public Producto() {}

    public Producto(String id) {
        this.id = id;
    }

    public boolean esCritico() {
        return stockCritico != null && stock <= stockCritico;
    }

    public void desactivar() {
        activo = false;
    }
}
