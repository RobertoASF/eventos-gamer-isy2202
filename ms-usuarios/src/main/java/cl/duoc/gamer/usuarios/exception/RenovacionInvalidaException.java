package cl.duoc.gamer.usuarios.exception;

public class RenovacionInvalidaException extends RuntimeException {

    public RenovacionInvalidaException() {
        super("La sesión terminó. Vuelve a iniciar sesión");
    }
}
