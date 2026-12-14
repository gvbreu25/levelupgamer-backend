package cl.duoc.levelupgamer.controlador;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.servicio.CatalogoService;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorías")
public class CategoriaController {
    private final CatalogoService service;

    public CategoriaController(CatalogoService s) {
        service = s;
    }

    @GetMapping
    public List<CategoriaOut> listar() {
        return service.categorias();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaOut crear(@Valid @RequestBody CategoriaIn d) {
        return service.crearCategoria(d);
    }

    @PutMapping("/{id}")
    public CategoriaOut editar(@PathVariable Long id, @Valid @RequestBody CategoriaIn d) {
        return service.editarCategoria(id, d);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirar(@PathVariable Long id) {
        service.retirarCategoria(id);
    }
}
