package cl.duoc.levelupgamer.seguridad;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
@Configuration @OpenAPIDefinition(info=@Info(title="Level Up Gamer API",version="v1",description="Ejecuta GET /api/v1/auth/csrf y después POST /api/v1/auth/login para operaciones de escritura. Cookie HttpOnly gestionada por el navegador."))
public class SwaggerConfig {
}
