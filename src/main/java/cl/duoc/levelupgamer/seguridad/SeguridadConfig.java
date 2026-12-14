package cl.duoc.levelupgamer.seguridad;

import cl.duoc.levelupgamer.repositorio.SesionRepository;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;
import org.springframework.security.web.csrf.*;
import org.springframework.web.cors.*;
import org.springframework.web.util.WebUtils;

import java.time.Instant;
import java.util.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

@Configuration
public class SeguridadConfig {
    public static final String COOKIE = "levelup_sesion";

    @Bean
    SecurityFilterChain filtros(
            HttpSecurity http, JwtDecoder decoder, @Value("${app.cookie.secure}") boolean secure)
            throws Exception {
        var csrf = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrf.setCookieName("XSRF-TOKEN");
        csrf.setCookieCustomizer(c -> c.path("/").sameSite("Strict").secure(secure));
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        var provider = new JwtAuthenticationProvider(decoder);
        provider.setJwtAuthenticationConverter(converter);
        var filtro = new BearerTokenAuthenticationFilter(new ProviderManager(provider));
        filtro.setAuthenticationEntryPoint(
                (req, res, error) -> {
                    var borrar =
                            ResponseCookie.from(COOKIE, "")
                                    .httpOnly(true)
                                    .secure(secure)
                                    .sameSite("Strict")
                                    .path("/api/v1")
                                    .maxAge(0)
                                    .build();
                    res.addHeader("Set-Cookie", borrar.toString());
                    res.setStatus(401);
                });
        filtro.setBearerTokenResolver(
                req -> {
                    String path = req.getServletPath();
                    if (path.isEmpty()) path = req.getRequestURI();
                    if (!path.startsWith("/api/v1/")) return null;
                    if (List.of("/api/v1/auth/csrf", "/api/v1/auth/login", "/api/v1/auth/registro")
                            .contains(path)) return null;
                    if (req.getMethod().equals("GET") && path.startsWith("/api/v1/productos"))
                        return null;
                    var c = WebUtils.getCookie(req, COOKIE);
                    return c == null ? null : c.getValue();
                });
        var tienda = new WebExpressionAuthorizationManager("!hasRole('VENDEDOR')");
        return http.cors(Customizer.withDefaults())
                .logout(c -> c.disable())
                .csrf(
                        c ->
                                c.csrfTokenRepository(csrf)
                                        .csrfTokenRequestHandler(
                                                new CsrfTokenRequestAttributeHandler()))
                .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(
                        c -> c.authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint()))
                .addFilter(filtro)
                .authorizeHttpRequests(
                        r ->
                                r.requestMatchers(
                                                "/swagger-ui.html",
                                                "/swagger-ui/**",
                                                "/v3/api-docs",
                                                "/v3/api-docs/**",
                                                "/error")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/api/v1/auth/csrf",
                                                "/api/v1/productos/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/v1/categorias")
                                        .access(tienda)
                                        .requestMatchers(HttpMethod.POST, "/api/v1/contacto")
                                        .access(tienda)
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/api/v1/auth/login",
                                                "/api/v1/auth/registro")
                                        .permitAll()
                                        .requestMatchers(
                                                "/api/v1/auth/me",
                                                "/api/v1/auth/renovar",
                                                "/api/v1/auth/logout")
                                        .authenticated()
                                        .requestMatchers(
                                                "/api/v1/productos/**",
                                                "/api/v1/categorias/**",
                                                "/api/v1/usuarios/**",
                                                "/api/v1/contacto/**")
                                        .hasRole("ADMINISTRADOR")
                                        .requestMatchers(HttpMethod.GET, "/api/v1/pedidos/mios")
                                        .hasAnyRole("CLIENTE", "ADMINISTRADOR")
                                        .requestMatchers(HttpMethod.POST, "/api/v1/pedidos")
                                        .hasAnyRole("CLIENTE", "ADMINISTRADOR")
                                        .requestMatchers(HttpMethod.GET, "/api/v1/pedidos/**")
                                        .hasAnyRole("ADMINISTRADOR", "VENDEDOR")
                                        .anyRequest()
                                        .denyAll())
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.frontend.origin}") String origen) {
        var c = new CorsConfiguration();
        c.setAllowedOrigins(List.of(origen));
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
        c.setAllowCredentials(true);
        c.setExposedHeaders(List.of("Location"));
        var s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/api/**", c);
        return s;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecretKey clave(@Value("${app.jwt.secret}") String secret) {
        byte[] b = Base64.getDecoder().decode(secret);
        if (b.length < 32)
            throw new IllegalStateException(
                    "Configura JWT_SECRET en Base64 con 32 bytes aleatorios.");
        return new SecretKeySpec(b, "HmacSHA256");
    }

    @Bean
    JwtEncoder encoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder decoder(SecretKey key, SesionRepository sesiones) {
        var d = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        OAuth2TokenValidator<Jwt> activa =
                t -> {
                    try {
                        if (t.getExpiresAt() != null
                                && t.getExpiresAt().isAfter(Instant.now())
                                && t.getClaimAsString("sid") != null
                                && sesiones.existsByIdAndUsuarioIdAndVenceAfter(
                                        t.getClaimAsString("sid"),
                                        Long.valueOf(t.getSubject()),
                                        Instant.now())) return OAuth2TokenValidatorResult.success();
                    } catch (IllegalArgumentException e) {
                    }
                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error("invalid_token", "Sesión inválida.", null));
                };
        d.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer("levelupgamer"), activa));
        return d;
    }
}
