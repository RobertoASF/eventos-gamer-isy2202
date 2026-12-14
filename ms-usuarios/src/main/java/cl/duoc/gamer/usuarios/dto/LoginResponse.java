package cl.duoc.gamer.usuarios.dto;

public record LoginResponse(String token, String tipo, long expiraEnSegundos, UsuarioResponse usuario) {

    // Evita que el token aparezca si el objeto llega a imprimirse
    @Override
    public String toString() {
        return "LoginResponse[usuario=" + usuario + "]";
    }
}
