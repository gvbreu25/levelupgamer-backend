package cl.duoc.levelupgamer.repositorio;

import cl.duoc.levelupgamer.modelo.*;

import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findAllByOrderByFechaDesc();

    List<Boleta> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
}
