package cl.duoc.gamer.web.cliente;

import cl.duoc.gamer.web.cliente.dto.LoginRespuesta;
import cl.duoc.gamer.web.cliente.dto.LoginSolicitud;
import cl.duoc.gamer.web.cliente.dto.Perfil;
import cl.duoc.gamer.web.modelo.PerfilForm;
import cl.duoc.gamer.web.modelo.RegistroForm;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ClienteUsuarios {

    private static final String RUTA_PERFIL = "/api/usuarios/perfil";

    private final RestClient restClient;

    public ClienteUsuarios(RestClient.Builder builder, @Value("${servicios.usuarios.url}") String urlBase) {
        this.restClient = FabricaClientes.crear(builder, urlBase);
    }

    // Devuelve vacio cuando la API rechaza las credenciales.
    // Si la cuenta esta bloqueada por intentos fallidos lanza CuentaBloqueadaException
    public Optional<LoginRespuesta> login(String nombreUsuario, String password) {
        try {
            LoginRespuesta respuesta = publicar("/api/auth/login")
                    .body(new LoginSolicitud(nombreUsuario, password))
                    .retrieve()
                    .body(LoginRespuesta.class);
            return Optional.ofNullable(respuesta);
        } catch (HttpClientErrorException.TooManyRequests ex) {
            throw new CuentaBloqueadaException();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.BadRequest ex) {
            return Optional.empty();
        }
    }

    // Devuelve vacio cuando la sesion ya no se puede renovar: vencio, se cerro o el token ya se habia usado
    public Optional<LoginRespuesta> renovar(String tokenRenovacion) {
        try {
            return Optional.ofNullable(publicar("/api/auth/renovar")
                    .body(Map.of("tokenRenovacion", tokenRenovacion))
                    .retrieve()
                    .body(LoginRespuesta.class));
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.BadRequest ex) {
            return Optional.empty();
        }
    }

    public void salir(String tokenRenovacion) {
        publicar("/api/auth/salir")
                .body(Map.of("tokenRenovacion", tokenRenovacion))
                .retrieve()
                .toBodilessEntity();
    }

    public void registrar(RegistroForm datos, boolean empresa) {
        publicar(empresa ? "/api/registro/empresas" : "/api/registro/usuarios")
                .body(datos)
                .retrieve()
                .toBodilessEntity();
    }

    public Perfil perfil(String token) {
        return restClient.get()
                .uri(RUTA_PERFIL)
                .headers(cabeceras -> cabeceras.setBearerAuth(token))
                .retrieve()
                .body(Perfil.class);
    }

    public void actualizarPerfil(String token, PerfilForm datos) {
        restClient.put()
                .uri(RUTA_PERFIL)
                .headers(cabeceras -> cabeceras.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(datos)
                .retrieve()
                .toBodilessEntity();
    }

    private RestClient.RequestBodySpec publicar(String ruta) {
        TokenCsrf csrf = pedirTokenCsrf();
        return restClient.post()
                .uri(ruta)
                .header(csrf.cabecera(), csrf.token())
                .header(HttpHeaders.COOKIE, csrf.cookie())
                .contentType(MediaType.APPLICATION_JSON);
    }

    // ms-usuarios valida el token CSRF por doble envio: el mismo valor en la cookie y en el encabezado
    private TokenCsrf pedirTokenCsrf() {
        ResponseEntity<Map<String, String>> respuesta = restClient.get()
                .uri("/api/auth/csrf")
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() { });
        Map<String, String> cuerpo = respuesta.getBody();
        String cookie = respuesta.getHeaders().getOrEmpty(HttpHeaders.SET_COOKIE).stream()
                .filter(valor -> valor.startsWith("XSRF-TOKEN="))
                .map(valor -> valor.split(";", 2)[0])
                .findFirst()
                .orElseThrow(() -> new RestClientException("ms-usuarios no entrego la cookie del token CSRF"));
        if (cuerpo == null || cuerpo.get("cabecera") == null || cuerpo.get("token") == null) {
            throw new RestClientException("ms-usuarios no entrego el token CSRF");
        }
        return new TokenCsrf(cuerpo.get("cabecera"), cuerpo.get("token"), cookie);
    }

    private record TokenCsrf(String cabecera, String token, String cookie) {
    }

    public static class CuentaBloqueadaException extends RuntimeException {

        public CuentaBloqueadaException() {
            super("Cuenta bloqueada temporalmente por intentos fallidos");
        }
    }
}
