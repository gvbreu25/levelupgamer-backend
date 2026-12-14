package cl.duoc.levelupgamer.modelo;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "sesion")
public class Sesion {
    @Id
    @Column(length = 36)
    public String id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_id")
    public Usuario usuario;

    @Column(nullable = false)
    public Instant vence;

    public Sesion() {}

    public Sesion(String id, Usuario usuario, Instant vence) {
        this.id = id;
        this.usuario = usuario;
        this.vence = vence;
    }
}
