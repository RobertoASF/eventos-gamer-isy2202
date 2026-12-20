package cl.duoc.gamer.web.modelo;

import lombok.Getter;
import lombok.Setter;

// Las reglas de cada dato las revisa ms-usuarios. ErroresApi muestra su respuesta junto a cada campo
@Getter
@Setter
public class RegistroForm {

    private String nombreUsuario;
    private String nombre;
    private String email;
    private String password;
    private String confirmacion;
    private String razonSocial;
    private String rut;
}
