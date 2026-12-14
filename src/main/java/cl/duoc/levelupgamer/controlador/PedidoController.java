package cl.duoc.levelupgamer.controlador;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.servicio.PedidoService;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos")
public class PedidoController {
    private final PedidoService service;

    public PedidoController(PedidoService s) {
        service = s;
    }

    @GetMapping
    public List<PedidoOut> listar() {
        return service.listar();
    }

    @GetMapping("/mios")
    public List<PedidoOut> mios(@AuthenticationPrincipal Jwt t) {
        return service.propios(Long.valueOf(t.getSubject()));
    }

    @GetMapping("/{id}")
    public PedidoOut detalle(@PathVariable Long id) {
        return service.detalle(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoOut crear(@Valid @RequestBody PedidoIn d, @AuthenticationPrincipal Jwt t) {
        return service.registrar(Long.valueOf(t.getSubject()), d);
    }
}
