package cl.duoc.levelupgamer;

import static org.junit.jupiter.api.Assertions.*;

import cl.duoc.levelupgamer.modelo.Boleta;
import cl.duoc.levelupgamer.modelo.Producto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

class BoletaTest {
    @Test
    void conservaPrecioYNombreAunqueCambieElCatalogo() {
        Producto p = new Producto("PR1");
        p.nombre = "Control";
        p.precio = new BigDecimal("1250.25");
        Boleta b = new Boleta();
        b.agregar(p, 2);
        p.precio = BigDecimal.ZERO;
        p.nombre = "Otro";
        b.agregar(p, 1);
        assertEquals(new BigDecimal("2500.50"), b.total);
        assertEquals("Control", b.detalles.getFirst().nombreProducto);
        assertEquals(BigDecimal.ZERO, b.detalles.getLast().subtotal);
    }

    @Test
    void avisaSoloConUmbralConfiguradoEInclusivo() {
        Producto p = new Producto("PR2");
        p.stock = 2;
        assertFalse(p.esCritico());
        p.stockCritico = 2;
        assertTrue(p.esCritico());
        p.stock = 1;
        assertTrue(p.esCritico());
        p.stock = 3;
        assertFalse(p.esCritico());
    }
}
