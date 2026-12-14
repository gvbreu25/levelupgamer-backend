# Level Up Gamer · API REST

DSY1104 · Desarrollo Fullstack II · proyecto individual. Spring Boot 3.5, Java 21, Maven 3.9, Spring Data JPA, MySQL, Spring Security y JWT. Datos ficticios. Sin cobros reales.

## Inicio en Windows

1. Inicia Apache y MySQL en XAMPP. Comprueba el puerto. En phpMyAdmin abre SQL, copia crear_base.sql, sustituye CAMBIAR_CLAVE solo en la sesión local y ejecuta. Si levelup ya existe, el script conserva su clave. Solo se necesita la base levelupgamer.
2. En IntelliJ abre pom.xml como proyecto Maven, selecciona SDK 21 y sincroniza. Configura Run > Edit Configurations > LevelUpGamerApplication > Environment variables. Evita guardar la configuración como archivo compartido.
3. Define las variables que siguen. Genera JWT_SECRET en PowerShell y conserva la salida en privado.

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
[Convert]::ToBase64String($bytes)
```

| Variable | Valor |
|---|---|
| DB_URL | jdbc:mariadb://localhost:3306/levelupgamer (para XAMPP con MariaDB, ajusta el puerto si corresponde) |
| DB_USER | levelup |
| DB_PASSWORD | La clave privada elegida al crear el usuario |
| JWT_SECRET | Resultado Base64 anterior |
| DEMO_ADMIN_PASSWORD | Clave local para admin.levelup@duoc.cl |
| DEMO_VENDOR_PASSWORD | Clave local para ventas.levelup@duoc.cl |
| DEMO_CLIENT_PASSWORD | Clave local para cliente.levelup@gmail.com |

Elige tres claves ficticias distintas de 10 caracteres. El anexo exige entre 4 y 10. Las cuentas se crean al iniciar si no existen y se proporciona su variable. Cambiar la variable después no cambia la clave guardada.

4. Ejecuta LevelUpGamerApplication sin perfiles activos. Alternativa con variables de entorno ya definidas y Maven disponible, `mvn spring-boot:run`. Hibernate actualiza el esquema. Comprueba `SELECT id,nombre,stock FROM producto;` en phpMyAdmin.
5. Abre http://localhost:8080/swagger-ui.html y el [frontend](https://github.com/gvbreu25/levelupgamer-frontend). Antes de cada POST, PUT o DELETE repite GET /api/v1/auth/csrf. En Swagger ejecuta GET /api/v1/auth/csrf y POST /api/v1/auth/login con email y password. La sesión viaja en cookie HttpOnly. Consulta GET /api/v1/auth/me. Renueva con POST /auth/renovar bajo la misma base y termina con POST /auth/logout.

## Verificación

`mvn clean verify` compila y ejecuta las pruebas con H2 aislado. El perfil local también usa H2 y queda reservado para desarrollo. En MySQL usa siempre el perfil predeterminado. Origen permitido por defecto http://localhost:5173. Para HTTPS configura COOKIE_SECURE=true y FRONTEND_ORIGIN. No subas secretos ni datos reales.

El arreglo de regiones y comunas deriva del Anexo 2 de DSY1104, Duoc UC. Organización por capas según los tutoriales de EA3. Desarrollo individual con asistencia de IA para revisión, implementación y pruebas.

Si tu servidor es MySQL de Oracle, usa DB_URL=jdbc:mysql://localhost:3306/levelupgamer. El proyecto incluye ambos controladores JDBC. En XAMPP comprueba el motor mediante SELECT VERSION() antes de elegir la URL.
