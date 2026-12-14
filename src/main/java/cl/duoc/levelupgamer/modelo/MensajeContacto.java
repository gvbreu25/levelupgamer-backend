package cl.duoc.levelupgamer.modelo;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "mensaje_contacto")
public class MensajeContacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 100)
    public String nombre;

    @Column(length = 100)
    public String correo;

    @Column(nullable = false, length = 500)
    public String comentario;

    @Column(nullable = false)
    public Instant fecha = Instant.now();
}
