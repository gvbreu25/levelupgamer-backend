package cl.duoc.levelupgamer;

import cl.duoc.levelupgamer.servicio.Validacion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidacionTest {
    
    @Test
    void compruebaRun() {
        assertTrue(Validacion.runValido("100000016"));
        assertFalse(Validacion.runValido("100000019"));
        assertFalse(Validacion.runValido("10000001-6"));
    }
}
