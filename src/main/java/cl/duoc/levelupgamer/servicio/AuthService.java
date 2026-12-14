package cl.duoc.levelupgamer.servicio;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.modelo.*;
import cl.duoc.levelupgamer.repositorio.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;

@Service
@Transactional
public class AuthService {
    private final UsuarioRepository usuarios;
    private final UsuarioService cuentas;
    private final SesionRepository sesiones;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwt;
    private final String dummy;

    public AuthService(
            UsuarioRepository u,
            UsuarioService cuentas,
            SesionRepository s,
            PasswordEncoder e,
            JwtEncoder jwt) {
        usuarios = u;
        this.cuentas = cuentas;
        sesiones = s;
        encoder = e;
        this.jwt = jwt;
        dummy = e.encode(UUID.randomUUID().toString());
    }

    public record Credenciales(UsuarioOut usuario, String token, Duration vigencia) {}

    public Credenciales registro(UsuarioIn d) {
        return abrir(cuentas.registrar(d));
    }

    public Credenciales login(Login d) {
        Usuario u =
                usuarios.findByCorreoIgnoreCase(d.email().strip())
                        .filter(x -> x.activo)
                        .orElse(null);
        if (!encoder.matches(d.password(), u == null ? dummy : u.passwordHash) || u == null)
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        return abrir(u);
    }

    @Transactional(readOnly = true)
    public UsuarioOut perfil(Jwt token) {
        return UsuarioOut.de(sesion(token).usuario);
    }

    @Transactional(readOnly = true)
    public Credenciales renovar(Jwt token) {
        return emitir(sesion(token));
    }

    public void logout(Jwt token) {
        sesiones.deleteById(token.getClaimAsString("sid"));
    }

    private Sesion sesion(Jwt token) {
        return sesiones.findById(token.getClaimAsString("sid"))
                .filter(s -> s.vence.isAfter(Instant.now()) && s.usuario.activo)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED, "Sesión vencida."));
    }

    private Credenciales abrir(Usuario u) {
        Instant ahora = Instant.now();
        sesiones.deleteByVenceBefore(ahora);
        return emitir(
                sesiones.save(
                        new Sesion(
                                UUID.randomUUID().toString(), u, ahora.plus(Duration.ofHours(8)))));
    }

    private Credenciales emitir(Sesion s) {
        Instant ahora = Instant.now(), vence = ahora.plus(Duration.ofMinutes(30));
        if (vence.isAfter(s.vence)) vence = s.vence;
        var claims =
                JwtClaimsSet.builder()
                        .id(UUID.randomUUID().toString())
                        .issuer("levelupgamer")
                        .subject(s.usuario.id.toString())
                        .issuedAt(ahora)
                        .expiresAt(vence)
                        .claim("sid", s.id)
                        .claim("roles", List.of(s.usuario.rol.name()))
                        .build();
        String token =
                jwt.encode(
                                JwtEncoderParameters.from(
                                        JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                        .getTokenValue();
        return new Credenciales(UsuarioOut.de(s.usuario), token, Duration.between(ahora, vence));
    }
}
