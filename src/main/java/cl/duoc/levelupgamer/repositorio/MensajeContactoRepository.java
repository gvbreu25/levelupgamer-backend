package cl.duoc.levelupgamer.repositorio;

import cl.duoc.levelupgamer.modelo.*;

import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface MensajeContactoRepository extends JpaRepository<MensajeContacto, Long> {
    List<MensajeContacto> findAllByOrderByFechaDesc();
}
