package cl.duoc.gamer.web.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

// Los nombres de los campos coinciden con los de la API, que es la que revisa cada dato
@Getter
@Setter
public class EventoForm {

    public static final int MAXIMO_EXPOSITORES = 5;

    private String nombre;
    private String resumen;
    private String descripcion;
    private Long videojuegoId;
    private Long categoriaId;
    private String modalidad = "PRESENCIAL";
    private String pais = "Chile";
    private String ciudad;
    private String lugar;
    private String enlaceAcceso;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime fechaInicio;
    private String organizador;
    private String requisitos;
    private String inscripcion;
    private int valorEntrada;
    private int cupos = 50;
    private boolean estacionamiento;
    private boolean locomocion;
    private boolean comida;
    private boolean alojamiento;
    private List<ExpositorForm> expositores = new ArrayList<>();

    // El formulario siempre muestra la misma cantidad de filas para expositores
    public void completarFilas() {
        while (expositores.size() < MAXIMO_EXPOSITORES) {
            expositores.add(new ExpositorForm());
        }
    }

    public void quitarFilasVacias() {
        expositores.removeIf(ExpositorForm::vacio);
    }
}
