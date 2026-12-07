package pe.edu.senati.citas_admin_web;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:recepcionistas_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.devtools.restart.enabled=false"
})
@ActiveProfiles("demo")
class RecepcionistasIntegrationTests {

    @LocalServerPort
    private int puerto;

    private final HttpClient cliente = HttpClient.newBuilder()
            .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
            .build();

    @Test
    @Sql(statements = "UPDATE usuarios SET activo = FALSE WHERE id = 11")
    void listaYDetalleRenderizanLosDatosDeLaCuentaEnElServidor() throws Exception {
        iniciarSesion();

        HttpResponse<String> lista = get("/recepcionistas");
        assertThat(lista.statusCode()).isEqualTo(200);
        assertThat(lista.body()).contains("href=\"/recepcionistas/1\"", "Ver cuenta", "href=\"/hibernate\"");

        HttpResponse<String> listaAnterior = get("/web/recepcionistas?turno=TARDE&ok");
        assertThat(listaAnterior.statusCode()).isEqualTo(200);
        assertThat(listaAnterior.body()).contains("Jorge Castro Lima", "Los cambios se guardaron.")
                .doesNotContain("Rosa Medina Torres");

        HttpResponse<String> activa = get("/recepcionistas/1");
        assertThat(activa.statusCode()).isEqualTo(200);
        assertThat(activa.body()).contains("Cuenta de usuario", "rosa.medina@terapias.pe", "Activa</span>")
                .doesNotContain("th:", "<script", "/api/recepcionistas/");

        HttpResponse<String> inactiva = get("/recepcionistas/2");
        assertThat(inactiva.statusCode()).isEqualTo(200);
        assertThat(inactiva.body()).contains("jorge.castro@terapias.pe", "estado estado-inactivo", "Inactiva</span>");
    }

    @Test
    void detalleExigeSesionYDevuelve404ParaUnaRecepcionistaInexistente() throws Exception {
        HttpResponse<String> sinSesion = get("/recepcionistas/1");
        assertThat(sinSesion.statusCode()).isEqualTo(302);
        assertThat(sinSesion.headers().firstValue("Location")).contains("/web/login");

        iniciarSesion();
        assertThat(get("/recepcionistas/99999").statusCode()).isEqualTo(404);
    }

    @Test
    void hibernateSigueDisponibleParaUnAdministrador() throws Exception {
        HttpResponse<String> sinSesion = get("/hibernate");
        assertThat(sinSesion.statusCode()).isEqualTo(302);
        assertThat(sinSesion.headers().firstValue("Location")).contains("/web/login");

        iniciarSesion();
        HttpResponse<String> pagina = get("/hibernate");
        assertThat(pagina.statusCode()).isEqualTo(200);
        assertThat(pagina.body()).contains("Hibernate por dentro");
    }

    private void iniciarSesion() throws Exception {
        HttpRequest login = HttpRequest.newBuilder(url("/web/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("email=admin%40terapias.pe&password=Clave123"))
                .build();
        assertThat(cliente.send(login, HttpResponse.BodyHandlers.discarding()).statusCode()).isEqualTo(302);
    }

    private HttpResponse<String> get(String ruta) throws Exception {
        return cliente.send(HttpRequest.newBuilder(url(ruta)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI url(String ruta) {
        return URI.create("http://localhost:" + puerto + ruta);
    }
}
