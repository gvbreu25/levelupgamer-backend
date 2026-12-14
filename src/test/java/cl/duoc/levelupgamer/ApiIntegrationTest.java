package cl.duoc.levelupgamer;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:levelup-test;DB_CLOSE_DELAY=-1",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.jpa.hibernate.ddl-auto=create-drop"
        })
@AutoConfigureMockMvc
class ApiIntegrationTest {
    private static final String adminClave = claveTemporal();
    private static final String ventaClave = claveTemporal();

    private static String claveTemporal() {
        return java.util.UUID.randomUUID().toString().substring(0, 8);
    }

    @org.springframework.test.context.DynamicPropertySource
    static void datosDePrueba(org.springframework.test.context.DynamicPropertyRegistry registro) {
        byte[] bytes = new byte[32];
        new java.security.SecureRandom().nextBytes(bytes);
        registro.add("app.jwt.secret", () -> java.util.Base64.getEncoder().encodeToString(bytes));
        registro.add("app.demo.admin-password", () -> adminClave);
        registro.add("app.demo.vendor-password", () -> ventaClave);
        registro.add("app.demo.client-password", () -> "");
    }

    @Autowired MockMvc mvc;

    @Test
    void crudConRoles() throws Exception {
        mvc.perform(get("/api/v1/productos")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/usuarios")).andExpect(status().isUnauthorized());
        Cookie csrf =
                mvc.perform(get("/api/v1/auth/csrf"))
                        .andExpect(status().isNoContent())
                        .andReturn()
                        .getResponse()
                        .getCookie("XSRF-TOKEN");
        Cookie admin = login(csrf, "admin.levelup@duoc.cl", adminClave);
        Cookie vendedor = login(csrf, "ventas.levelup@duoc.cl", ventaClave);
        mvc.perform(get("/api/v1/auth/me").cookie(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMINISTRADOR"));
        mvc.perform(get("/api/v1/usuarios").cookie(vendedor)).andExpect(status().isForbidden());
        String producto =
                "{\"id\":\"TEST001\",\"name\":\"Producto de"
                    + " prueba\",\"categoryId\":1,\"price\":1000,\"stock\":5,\"criticalStock\":2,\"description\":\"Prueba\",\"offer\":false}\n";
        mvc.perform(
                        post("/api/v1/productos")
                                .cookie(csrf, vendedor)
                                .header("X-XSRF-TOKEN", csrf.getValue())
                                .contentType(APPLICATION_JSON)
                                .content(producto))
                .andExpect(status().isForbidden());
        mvc.perform(
                        post("/api/v1/productos")
                                .cookie(csrf, admin)
                                .header("X-XSRF-TOKEN", csrf.getValue())
                                .contentType(APPLICATION_JSON)
                                .content(producto))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/productos/TEST001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(5));
        mvc.perform(
                        put("/api/v1/productos/TEST001")
                                .cookie(csrf, admin)
                                .header("X-XSRF-TOKEN", csrf.getValue())
                                .contentType(APPLICATION_JSON)
                                .content(producto.replace("1000", "1500")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(1500));
        mvc.perform(
                        delete("/api/v1/productos/TEST001")
                                .cookie(csrf, admin)
                                .header("X-XSRF-TOKEN", csrf.getValue()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/productos/TEST001")).andExpect(status().isNotFound());
    }

    private Cookie login(Cookie csrf, String email, String clave) throws Exception {
        return mvc.perform(
                        post("/api/v1/auth/login")
                                .cookie(csrf)
                                .header("X-XSRF-TOKEN", csrf.getValue())
                                .contentType(APPLICATION_JSON)
                                .content(
                                        "{\"email\":\""
                                                + email
                                                + "\",\"password\":\""
                                                + clave
                                                + "\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getCookie("levelup_sesion");
    }
}
