package cl.duoc.levelupgamer;

import static org.junit.jupiter.api.Assertions.*;

import cl.duoc.levelupgamer.servicio.Validacion;

import org.junit.jupiter.api.Test;

class ValidacionTest {

    @Test
    void compruebaRun() {
        assertTrue(Validacion.runValido("100000016"));
        assertFalse(Validacion.runValido("0000000"));
        assertFalse(Validacion.runValido(null));
        assertFalse(Validacion.runValido("100000019"));
        assertFalse(Validacion.runValido("10000001-6"));
    }
}
