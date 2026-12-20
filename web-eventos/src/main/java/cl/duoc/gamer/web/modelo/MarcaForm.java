package cl.duoc.gamer.web.modelo;

import cl.duoc.gamer.web.cliente.dto.Marca;
import cl.duoc.gamer.web.cliente.dto.Opcion;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MarcaForm {

    private String nombre;
    private String descripcion;
    private List<Long> eventos = new ArrayList<>();

    public static MarcaForm desde(Marca marca) {
        MarcaForm formulario = new MarcaForm();
        formulario.setNombre(marca.nombre());
        formulario.setDescripcion(marca.descripcion());
        formulario.setEventos(new ArrayList<>(marca.eventos().stream().map(Opcion::id).toList()));
        return formulario;
    }
}
