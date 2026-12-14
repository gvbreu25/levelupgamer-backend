package cl.duoc.levelupgamer.repositorio;
import cl.duoc.levelupgamer.modelo.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.*;
public interface ProductoRepository extends JpaRepository<Producto,String> {
    List<Producto> findByActivoTrueOrderByIdAsc();
    Optional<Producto> findByIdAndActivoTrue(String id);
    boolean existsByCategoriaIdAndActivoTrue(Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Producto p where p.id=:id and p.activo=true") Optional<Producto> bloquear(@Param("id") String id);
}
