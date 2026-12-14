package cl.duoc.levelupgamer.servicio;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
public class Validacion {
    private final Map<Integer, Integer> comunas = new HashMap<>();

    public Validacion(ObjectMapper mapper) throws java.io.IOException {
        try (var in = new ClassPathResource("zonas.json").getInputStream()) {
            for (var c : mapper.readTree(in).get("comunas"))
                comunas.put(c.get("id").asInt(), c.get("id_region").asInt());
        }
    }

    public void zona(Integer region, Integer comuna) {
        if (!Objects.equals(comunas.get(comuna), region) || region == null)
            throw error("La comuna no corresponde a la región.");
    }

    public static boolean runValido(String run) {
        if (run == null || !run.matches("[0-9]{6,8}[0-9Kk]")) return false;
        if (run.substring(0, run.length() - 1).matches("0+")) return false;
        String n = run.toUpperCase(Locale.ROOT);
        int suma = 0, factor = 2;
        for (int i = n.length() - 2; i >= 0; i--) {
            suma += (n.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int dv = 11 - suma % 11;
        char esperado = dv == 11 ? '0' : dv == 10 ? 'K' : (char) ('0' + dv);
        return n.charAt(n.length() - 1) == esperado;
    }

    public static ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
