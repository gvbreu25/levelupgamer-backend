package cl.duoc.levelupgamer.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "categoria")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true, length = 100)
    public String nombre;

    @Column(nullable = false)
    public boolean activa = true;

    public Categoria() {}

    public Categoria(String nombre) {
        this.nombre = nombre;
    }
}
