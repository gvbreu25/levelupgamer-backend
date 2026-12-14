package cl.duoc.levelupgamer.repositorio;
import cl.duoc.levelupgamer.modelo.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.*;
public interface SesionRepository extends JpaRepository<Sesion,String> {
    boolean existsByIdAndUsuarioIdAndVenceAfter(String id,Long usuarioId,Instant vence);
    void deleteByUsuarioId(Long usuarioId);
    void deleteByVenceBefore(Instant vence);
}
