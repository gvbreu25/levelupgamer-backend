package cl.duoc.levelupgamer.controlador;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.servicio.CatalogoService;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos")
public class ProductoController {
    private final CatalogoService service;

    public ProductoController(CatalogoService s) {
        service = s;
    }

    @GetMapping
    public List<ProductoOut> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ProductoOut obtener(@PathVariable String id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoOut crear(@Valid @RequestBody ProductoIn d) {
        return service.crear(d);
    }

    @PutMapping("/{id}")
    public ProductoOut editar(@PathVariable String id, @Valid @RequestBody ProductoIn d) {
        return service.editar(id, d);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirar(@PathVariable String id) {
        service.retirar(id);
    }
}
