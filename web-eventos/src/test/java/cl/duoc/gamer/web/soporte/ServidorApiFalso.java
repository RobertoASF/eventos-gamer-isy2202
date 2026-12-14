package cl.duoc.gamer.web.soporte;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Servidor HTTP local que reemplaza a los microservicios. Asi se revisa la peticion que realmente sale del
// cliente (ruta, encabezados y cuerpo) y no una simulacion del propio cliente
public class ServidorApiFalso implements AutoCloseable {

    public record Peticion(String metodo, String uri, Map<String, String> cabeceras, String cuerpo) {
    }

    private record Respuesta(int estado, String tipo, byte[] cuerpo, Map<String, String> cabeceras) {
    }

    private final HttpServer servidor;
    private final Map<String, Respuesta> respuestas = new HashMap<>();
    private final List<Peticion> peticiones = new ArrayList<>();

    public ServidorApiFalso() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        servidor.createContext("/", this::atender);
        servidor.start();
    }

    public String url() {
        return "http://localhost:" + servidor.getAddress().getPort();
    }

    public ServidorApiFalso responder(String metodo, String ruta, int estado, String json) {
        return responder(metodo, ruta, estado, "application/json", json.getBytes(StandardCharsets.UTF_8), Map.of());
    }

    public ServidorApiFalso responder(String metodo, String ruta, int estado, String tipo, byte[] cuerpo,
            Map<String, String> cabeceras) {
        respuestas.put(metodo + " " + ruta, new Respuesta(estado, tipo, cuerpo, cabeceras));
        return this;
    }

    public Peticion ultima() {
        return peticiones.get(peticiones.size() - 1);
    }

    private synchronized void atender(HttpExchange intercambio) throws IOException {
        Map<String, String> cabeceras = new HashMap<>();
        intercambio.getRequestHeaders().forEach((nombre, valores) -> cabeceras.put(nombre.toLowerCase(), valores.get(0)));
        peticiones.add(new Peticion(intercambio.getRequestMethod(), intercambio.getRequestURI().toString(), cabeceras,
                new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
        Respuesta respuesta = respuestas.getOrDefault(
                intercambio.getRequestMethod() + " " + intercambio.getRequestURI().getPath(),
                new Respuesta(404, "application/json", new byte[0], Map.of()));
        intercambio.getResponseHeaders().set("Content-Type", respuesta.tipo());
        respuesta.cabeceras().forEach(intercambio.getResponseHeaders()::set);
        boolean vacio = respuesta.cuerpo().length == 0;
        intercambio.sendResponseHeaders(respuesta.estado(), vacio ? -1 : respuesta.cuerpo().length);
        if (!vacio) {
            intercambio.getResponseBody().write(respuesta.cuerpo());
        }
        intercambio.close();
    }

    @Override
    public void close() {
        servidor.stop(0);
    }
}
