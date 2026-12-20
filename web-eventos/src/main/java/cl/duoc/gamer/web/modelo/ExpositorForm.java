package cl.duoc.gamer.web.modelo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExpositorForm {

    private String nombre;
    private String tema;

    boolean vacio() {
        return (nombre == null || nombre.isBlank()) && (tema == null || tema.isBlank());
    }
}
