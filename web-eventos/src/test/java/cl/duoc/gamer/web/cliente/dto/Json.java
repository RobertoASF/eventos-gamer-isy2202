package cl.duoc.gamer.web.cliente.dto;

import tools.jackson.databind.json.JsonMapper;

// Lee y escribe JSON igual que lo hacen los clientes de las API
final class Json {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private Json() {
    }

    static <T> T leer(String json, Class<T> tipo) {
        return MAPPER.readValue(json, tipo);
    }

    static String escribir(Object valor) {
        return MAPPER.writeValueAsString(valor);
    }
}
