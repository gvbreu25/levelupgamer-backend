package cl.duoc.levelupgamer.controlador;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.seguridad.SeguridadConfig;
import cl.duoc.levelupgamer.servicio.AuthService;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Sesión")
public class AuthController {
    private final AuthService service;
    private final boolean secure;

    public AuthController(AuthService s, @Value("${app.cookie.secure}") boolean secure) {
        service = s;
        this.secure = secure;
    }

    @GetMapping("/csrf")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void csrf(CsrfToken t) {
        t.getToken();
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioOut> login(@Valid @RequestBody Login d) {
        return responder(HttpStatus.OK, service.login(d));
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioOut> registro(@Valid @RequestBody UsuarioIn d) {
        return responder(HttpStatus.CREATED, service.registro(d));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioOut> me(@AuthenticationPrincipal Jwt t) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.perfil(t));
    }

    @PostMapping("/renovar")
    public ResponseEntity<UsuarioOut> renovar(@AuthenticationPrincipal Jwt t) {
        return responder(HttpStatus.OK, service.renovar(t));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt t) {
        service.logout(t);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO))
                .build();
    }

    private ResponseEntity<UsuarioOut> responder(HttpStatus status, AuthService.Credenciales c) {
        return ResponseEntity.status(status)
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie(c.token(), c.vigencia()))
                .body(c.usuario());
    }

    private String cookie(String token, Duration duration) {
        return ResponseCookie.from(SeguridadConfig.COOKIE, token)
                .path("/api/v1")
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .maxAge(duration)
                .build()
                .toString();
    }
}
