package cl.duoc.gamer.usuarios.dto;

public record LoginResponse(String token, String tipo, long expiraEnSegundos, String tokenRenovacion,
        UsuarioResponse usuario) {

    // Evita que los tokens aparezcan si el objeto llega a imprimirse
    @Override
    public String toString() {
        return "LoginResponse[usuario=" + usuario + "]";
    }
}
