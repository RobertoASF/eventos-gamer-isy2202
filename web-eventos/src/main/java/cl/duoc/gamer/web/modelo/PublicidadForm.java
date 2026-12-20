package cl.duoc.gamer.web.modelo;

import cl.duoc.gamer.web.cliente.dto.Publicidad;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PublicidadForm {

    private Long marcaId;
    private String titulo;
    private String mensaje;
    private int diseno = 1;
    private List<String> secciones = new ArrayList<>();
    private boolean activo = true;

    public static PublicidadForm desde(Publicidad aviso) {
        PublicidadForm formulario = new PublicidadForm();
        formulario.setMarcaId(aviso.marcaId());
        formulario.setTitulo(aviso.titulo());
        formulario.setMensaje(aviso.mensaje());
        formulario.setDiseno(Integer.parseInt(aviso.imagen().replaceAll("\\D", "")));
        formulario.setSecciones(new ArrayList<>(aviso.secciones()));
        formulario.setActivo(aviso.activo());
        return formulario;
    }
}
