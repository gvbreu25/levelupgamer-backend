package cl.duoc.levelupgamer.controlador;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestControllerAdvice
public class ApiErrores {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> negocio(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(
                        Map.of(
                                "message",
                                Objects.requireNonNullElse(
                                        ex.getReason(), "Solicitud rechazada.")));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException ex) {
        var errores = new LinkedHashMap<String, String>();
        ex.getBindingResult()
                .getFieldErrors()
                .forEach(
                        e ->
                                errores.putIfAbsent(
                                        e.getField(),
                                        Objects.requireNonNullElse(
                                                e.getDefaultMessage(), "Valor inválido.")));
        return ResponseEntity.badRequest()
                .body(Map.of("message", "Revisa los datos del formulario.", "fields", errores));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> json() {
        return ResponseEntity.badRequest()
                .body(Map.of("message", "JSON o tipo de dato incorrecto."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflicto() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "Conflicto con datos existentes."));
    }
}
