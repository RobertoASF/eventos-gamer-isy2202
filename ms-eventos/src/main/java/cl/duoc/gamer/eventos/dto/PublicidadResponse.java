package cl.duoc.gamer.eventos.dto;

import cl.duoc.gamer.eventos.model.Banner;
import cl.duoc.gamer.eventos.model.Seccion;
import java.util.Set;
import java.util.TreeSet;

public record PublicidadResponse(Long id, Long marcaId, String marca, String titulo, String mensaje, String imagen,
        Set<Seccion> secciones, boolean activo) {

    public static PublicidadResponse desde(Banner banner) {
        return new PublicidadResponse(banner.getId(), banner.getContratante().getId(), banner.getMarca(),
                banner.getTitulo(), banner.getMensaje(), banner.getImagen(), new TreeSet<>(banner.getSecciones()),
                banner.isActivo());
    }
}
