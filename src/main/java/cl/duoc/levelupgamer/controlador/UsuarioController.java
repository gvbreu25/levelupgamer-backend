package cl.duoc.levelupgamer.controlador;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.servicio.UsuarioService;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService s) {
        service = s;
    }

    @GetMapping
    public List<UsuarioOut> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public UsuarioOut obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioOut crear(@Valid @RequestBody UsuarioIn d) {
        return service.crear(d);
    }

    @PutMapping("/{id}")
    public UsuarioOut editar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioIn d,
            @AuthenticationPrincipal Jwt t) {
        return service.editar(id, d, Long.valueOf(t.getSubject()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirar(@PathVariable Long id, @AuthenticationPrincipal Jwt t) {
        service.retirar(id, Long.valueOf(t.getSubject()));
    }
}
