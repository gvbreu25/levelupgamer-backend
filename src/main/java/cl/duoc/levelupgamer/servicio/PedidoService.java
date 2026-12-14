package cl.duoc.levelupgamer.servicio;

import cl.duoc.levelupgamer.dto.Datos.*;
import cl.duoc.levelupgamer.modelo.*;
import cl.duoc.levelupgamer.repositorio.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class PedidoService {
    private final BoletaRepository boletas;
    private final ProductoRepository productos;
    private final UsuarioService usuarios;
    private final Validacion validacion;

    public PedidoService(BoletaRepository b, ProductoRepository p, UsuarioService u, Validacion v) {
        boletas = b;
        productos = p;
        usuarios = u;
        validacion = v;
    }

    public PedidoOut registrar(Long usuario, PedidoIn datos) {
        validacion.zona(datos.regionId(), datos.communeId());
        Boleta b = new Boleta();
        b.usuario = usuarios.buscar(usuario);
        b.direccion = datos.address().strip();
        b.regionId = datos.regionId();
        b.comunaId = datos.communeId();
        b.entrega = datos.delivery();
        Map<String, Integer> cantidades = new TreeMap<>();
        for (Item i : datos.items())
            cantidades.merge(CatalogoService.codigo(i.productId()), i.quantity(), Integer::sum);
        for (var i : cantidades.entrySet()) {
            Producto p =
                    productos
                            .bloquear(i.getKey())
                            .orElseThrow(
                                    () ->
                                            CatalogoService.conflicto(
                                                    "Producto no disponible: " + i.getKey()));
            if (i.getValue() > 1000)
                throw Validacion.error("Máximo 1000 unidades por producto y pedido.");
            if (i.getValue() > p.stock)
                throw CatalogoService.conflicto("Stock insuficiente: " + p.nombre);
            b.agregar(p, i.getValue());
            p.stock -= i.getValue();
        }
        return PedidoOut.de(boletas.saveAndFlush(b));
    }

    @Transactional(readOnly = true)
    public List<PedidoOut> listar() {
        return boletas.findAllByOrderByFechaDesc().stream().map(PedidoOut::de).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoOut> propios(Long id) {
        return boletas.findByUsuarioIdOrderByFechaDesc(id).stream().map(PedidoOut::de).toList();
    }

    @Transactional(readOnly = true)
    public PedidoOut detalle(Long id) {
        return PedidoOut.de(
                boletas.findById(id).orElseThrow(() -> CatalogoService.noExiste("Pedido")));
    }
}
