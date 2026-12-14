package cl.duoc.levelupgamer.repositorio;

import cl.duoc.levelupgamer.modelo.*;

import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByActivaTrueOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}
