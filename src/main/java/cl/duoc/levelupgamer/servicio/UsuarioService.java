package cl.duoc.levelupgamer.servicio;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.modelo.*;
import cl.duoc.levelupgamer.repositorio.*;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final SesionRepository sesiones;
    private final PasswordEncoder encoder;
    private final Validacion validacion;

    public UsuarioService(
            UsuarioRepository u, SesionRepository s, PasswordEncoder e, Validacion v) {
        usuarios = u;
        sesiones = s;
        encoder = e;
        validacion = v;
    }

    public Usuario registrar(UsuarioIn d) {
        return crearInterno(d, Rol.CLIENTE);
    }

    public UsuarioOut crear(UsuarioIn d) {
        if (d.role() == null) throw Validacion.error("Seleccione un rol.");
        return UsuarioOut.de(crearInterno(d, d.role()));
    }

    private Usuario crearInterno(UsuarioIn d, Rol rol) {
        if (d.password() == null || d.password().isBlank())
            throw Validacion.error("Contraseña requerida.");
        Usuario u = new Usuario();
        copiar(u, d, rol);
        return usuarios.saveAndFlush(u);
    }

    @Transactional(readOnly = true)
    public List<UsuarioOut> listar() {
        return usuarios.findByActivoTrueOrderByIdAsc().stream().map(UsuarioOut::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioOut obtener(Long id) {
        return UsuarioOut.de(buscar(id));
    }

    public UsuarioOut editar(Long id, UsuarioIn d, Long actor) {
        Usuario u = buscar(id);
        if (d.role() == null) throw Validacion.error("Seleccione un rol.");
        if (u.rol == Rol.ADMINISTRADOR
                && d.role() != Rol.ADMINISTRADOR
                && (id.equals(actor) || usuarios.countByRolAndActivoTrue(Rol.ADMINISTRADOR) <= 1))
            throw CatalogoService.conflicto("No se puede quitar este rol administrador.");
        copiar(u, d, d.role());
        sesiones.deleteByUsuarioId(id);
        return UsuarioOut.de(u);
    }

    public void retirar(Long id, Long actor) {
        Usuario u = buscar(id);
        if (id.equals(actor)
                || u.rol == Rol.ADMINISTRADOR
                        && usuarios.countByRolAndActivoTrue(Rol.ADMINISTRADOR) <= 1)
            throw CatalogoService.conflicto("No se puede retirar este administrador.");
        u.activo = false;
        sesiones.deleteByUsuarioId(id);
    }

    public Usuario buscar(Long id) {
        return usuarios.findById(id)
                .filter(u -> u.activo)
                .orElseThrow(() -> CatalogoService.noExiste("Usuario"));
    }

    private void copiar(Usuario u, UsuarioIn d, Rol rol) {
        if (!Validacion.runValido(d.run())) throw Validacion.error("RUN inválido.");
        validacion.zona(d.regionId(), d.communeId());
        String email = d.email().strip().toLowerCase(Locale.ROOT),
                run = d.run().toUpperCase(Locale.ROOT);
        if (usuarios.findByCorreoIgnoreCase(email)
                .filter(x -> !Objects.equals(x.id, u.id))
                .isPresent()) throw CatalogoService.conflicto("Correo ya registrado.");
        if (usuarios.findByRun(run).filter(x -> !Objects.equals(x.id, u.id)).isPresent())
            throw CatalogoService.conflicto("RUN ya registrado.");
        u.run = run;
        u.correo = email;
        u.nombre = d.name().strip();
        u.apellidos = d.surname().strip();
        u.fechaNacimiento = d.birthDate();
        u.regionId = d.regionId();
        u.comunaId = d.communeId();
        u.direccion = d.address().strip();
        u.rol = rol;
        if (d.password() != null) {
            if (d.password().isBlank()) throw Validacion.error("Contraseña inválida.");
            u.passwordHash = encoder.encode(d.password());
        }
    }
}
