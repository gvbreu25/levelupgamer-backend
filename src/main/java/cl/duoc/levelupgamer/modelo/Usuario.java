package cl.duoc.levelupgamer.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true, length = 9)
    public String run;

    @Column(nullable = false, length = 50)
    public String nombre;

    @Column(nullable = false, length = 100)
    public String apellidos;

    @Column(nullable = false, unique = true, length = 100)
    public String correo;

    @JsonIgnore
    @Column(nullable = false, length = 100)
    public String passwordHash;

    public LocalDate fechaNacimiento;

    @Column(nullable = false)
    public Integer regionId;

    @Column(nullable = false)
    public Integer comunaId;

    @Column(nullable = false, length = 300)
    public String direccion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Rol rol;

    @Column(nullable = false)
    public boolean activo = true;
}
