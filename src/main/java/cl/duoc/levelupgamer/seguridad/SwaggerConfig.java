package cl.duoc.levelupgamer.seguridad;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info =
                @Info(
                        title = "Level Up Gamer API",
                        version = "v1",
                        description =
                                "Antes de cada POST, PUT o DELETE ejecuta GET /api/v1/auth/csrf."
                                    + " Abre sesión con POST /api/v1/auth/login. El navegador"
                                    + " gestiona la cookie HttpOnly. El administrador escribe el"
                                    + " catálogo y gestiona usuarios. El vendedor solo consulta"
                                    + " productos y pedidos. El cliente registra y consulta sus"
                                    + " compras."))
public class SwaggerConfig {}
