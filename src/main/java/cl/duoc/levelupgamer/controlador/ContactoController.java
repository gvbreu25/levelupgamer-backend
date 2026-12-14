package cl.duoc.levelupgamer.controlador;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.modelo.MensajeContacto;
import cl.duoc.levelupgamer.repositorio.MensajeContactoRepository;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/contacto")
@Tag(name = "Contacto")
public class ContactoController {
    private final MensajeContactoRepository mensajes;

    public ContactoController(MensajeContactoRepository m) {
        mensajes = m;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> enviar(@Valid @RequestBody ContactoIn d) {
        var m = new MensajeContacto();
        m.nombre = d.name();
        m.correo = d.email();
        m.comentario = d.message();
        return Map.of("id", mensajes.save(m).id);
    }

    @GetMapping
    public List<MensajeContacto> listar() {
        return mensajes.findAllByOrderByFechaDesc();
    }
}
