package cl.duoc.gamer.web.cliente;

import cl.duoc.gamer.web.cliente.dto.EventoResumen;
import cl.duoc.gamer.web.cliente.dto.Marca;
import cl.duoc.gamer.web.cliente.dto.Publicidad;
import cl.duoc.gamer.web.modelo.EventoForm;
import cl.duoc.gamer.web.modelo.MarcaForm;
import cl.duoc.gamer.web.modelo.PublicidadForm;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

// Lo que publican los usuarios y las empresas en ms-eventos. Todas las llamadas usan el token de la sesion
@Component
public class ClientePublicaciones {

    private static final String EVENTOS = "/api/eventos";
    private static final String MARCAS = "/api/empresa/marcas";
    private static final String PUBLICIDAD = "/api/empresa/publicidad";
    private static final String CON_ID = "/{id}";

    private final RestClient restClient;

    public ClientePublicaciones(RestClient.Builder builder, @Value("${servicios.eventos.url}") String urlBase) {
        this.restClient = FabricaClientes.crear(builder, urlBase);
    }

    public List<EventoResumen> misEventos(String token) {
        return leer(token, EVENTOS + "/mios").body(new ParameterizedTypeReference<>() { });
    }

    public EventoForm evento(Long id, String token) {
        return leer(token, EVENTOS + "/{id}/edicion", id).body(EventoForm.class);
    }

    // Sin id publica un evento nuevo; con id cambia el que ya existe
    public void guardarEvento(Long id, String token, EventoForm datos) {
        guardar(EVENTOS, id, token, datos);
    }

    public void eliminarEvento(Long id, String token) {
        eliminar(EVENTOS, id, token);
    }

    public List<Marca> marcas(String token) {
        return leer(token, MARCAS).body(new ParameterizedTypeReference<>() { });
    }

    public void guardarMarca(Long id, String token, MarcaForm datos) {
        guardar(MARCAS, id, token, datos);
    }

    public void eliminarMarca(Long id, String token) {
        eliminar(MARCAS, id, token);
    }

    public List<Publicidad> publicidad(String token) {
        return leer(token, PUBLICIDAD).body(new ParameterizedTypeReference<>() { });
    }

    public void guardarPublicidad(Long id, String token, PublicidadForm datos) {
        guardar(PUBLICIDAD, id, token, datos);
    }

    public void eliminarPublicidad(Long id, String token) {
        eliminar(PUBLICIDAD, id, token);
    }

    private RestClient.ResponseSpec leer(String token, String ruta, Object... valores) {
        return restClient.get()
                .uri(ruta, valores)
                .headers(cabeceras -> cabeceras.setBearerAuth(token))
                .retrieve();
    }

    private void guardar(String ruta, Long id, String token, Object datos) {
        RestClient.RequestBodyUriSpec peticion = restClient.method(id == null ? HttpMethod.POST : HttpMethod.PUT);
        (id == null ? peticion.uri(ruta) : peticion.uri(ruta + CON_ID, id))
                .headers(cabeceras -> cabeceras.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(datos)
                .retrieve()
                .toBodilessEntity();
    }

    private void eliminar(String ruta, Long id, String token) {
        restClient.delete()
                .uri(ruta + CON_ID, id)
                .headers(cabeceras -> cabeceras.setBearerAuth(token))
                .retrieve()
                .toBodilessEntity();
    }
}
