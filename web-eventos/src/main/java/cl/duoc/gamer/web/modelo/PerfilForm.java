package cl.duoc.gamer.web.modelo;

import cl.duoc.gamer.web.cliente.dto.Perfil;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PerfilForm {

    private String nombreUsuario;
    private String nombre;
    private String avatar;
    private List<Long> juegos = new ArrayList<>();
    private boolean notificarEventos;
    private boolean notificarComunidad;

    public static PerfilForm desde(Perfil perfil) {
        PerfilForm formulario = new PerfilForm();
        formulario.setNombreUsuario(perfil.nombreUsuario());
        formulario.setNombre(perfil.nombre());
        formulario.setAvatar(perfil.avatar());
        formulario.setJuegos(new ArrayList<>(perfil.juegos()));
        formulario.setNotificarEventos(perfil.notificarEventos());
        formulario.setNotificarComunidad(perfil.notificarComunidad());
        return formulario;
    }
}
