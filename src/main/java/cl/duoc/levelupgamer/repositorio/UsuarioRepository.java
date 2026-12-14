package cl.duoc.levelupgamer.repositorio;
import cl.duoc.levelupgamer.modelo.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.*;
public interface UsuarioRepository extends JpaRepository<Usuario,Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    Optional<Usuario> findByRun(String run);
    List<Usuario> findByActivoTrueOrderByIdAsc();
    long countByRolAndActivoTrue(Rol rol);
}
