package cl.duoc.gamer.eventos.service;

import cl.duoc.gamer.eventos.dto.EventoDatos;
import cl.duoc.gamer.eventos.dto.EventoResumenResponse;
import cl.duoc.gamer.eventos.dto.ExpositorDatos;
import cl.duoc.gamer.eventos.exception.AccionNoPermitidaException;
import cl.duoc.gamer.eventos.exception.RecursoNoEncontradoException;
import cl.duoc.gamer.eventos.exception.SolicitudInvalidaException;
import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.model.Expositor;
import cl.duoc.gamer.eventos.model.Modalidad;
import cl.duoc.gamer.eventos.repository.CategoriaRepository;
import cl.duoc.gamer.eventos.repository.EventoRepository;
import cl.duoc.gamer.eventos.repository.VideojuegoRepository;
import cl.duoc.gamer.eventos.security.UsuarioToken;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Publicar, editar y eliminar eventos. Solo el autor o un ADMIN puede cambiar un evento
@Slf4j
@Service
@RequiredArgsConstructor
public class PublicacionService {

    // Frena a quien intente llenar el sitio con publicaciones automaticas
    static final int MAXIMO_POR_DIA = 10;
    private static final int PORTADAS = 16;

    private final EventoRepository eventoRepository;
    private final VideojuegoRepository videojuegoRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<EventoResumenResponse> mios(UsuarioToken usuario) {
        return eventoRepository.findByAutorIdOrderByFechaInicioDesc(usuario.id()).stream()
                .map(EventoResumenResponse::desde)
                .toList();
    }

    @Transactional
    public Long publicar(EventoDatos datos, UsuarioToken usuario) {
        LocalDateTime ahora = LocalDateTime.now();
        if (eventoRepository.countByAutorIdAndFechaPublicacionAfter(usuario.id(), ahora.minusDays(1))
                >= MAXIMO_POR_DIA) {
            throw new SolicitudInvalidaException("Puedes publicar hasta " + MAXIMO_POR_DIA + " eventos por día");
        }
        Evento evento = new Evento();
        evento.setAutorId(usuario.id());
        evento.setFechaPublicacion(ahora);
        copiar(datos, evento);
        evento.setImagenPortada("img/eventos/evento-%02d.svg".formatted(datos.videojuegoId() % PORTADAS + 1));
        Long id = eventoRepository.save(evento).getId();
        log.info("Usuario {} publico el evento {}", usuario.nombreUsuario(), id);
        return id;
    }

    @Transactional(readOnly = true)
    public EventoDatos paraEditar(Long id, UsuarioToken usuario) {
        return EventoDatos.desde(buscarPropio(id, usuario));
    }

    @Transactional
    public void editar(Long id, EventoDatos datos, UsuarioToken usuario) {
        copiar(datos, buscarPropio(id, usuario));
        log.info("Usuario {} edito el evento {}", usuario.nombreUsuario(), id);
    }

    @Transactional
    public void eliminar(Long id, UsuarioToken usuario) {
        eventoRepository.delete(buscarPropio(id, usuario));
        log.info("Usuario {} elimino el evento {}", usuario.nombreUsuario(), id);
    }

    private Evento buscarPropio(Long id, UsuarioToken usuario) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento con id " + id));
        if (!usuario.puedeEliminar(evento.getAutorId())) {
            log.warn("Usuario {} intento cambiar el evento {} de otra persona", usuario.nombreUsuario(), id);
            throw new AccionNoPermitidaException("Solo puedes cambiar los eventos que publicaste");
        }
        return evento;
    }

    private void copiar(EventoDatos datos, Evento evento) {
        boolean presencial = datos.modalidad() == Modalidad.PRESENCIAL;
        String ubicacion = presencial ? datos.lugar() : datos.enlaceAcceso();
        if (ubicacion == null || ubicacion.isBlank()) {
            throw new SolicitudInvalidaException(presencial ? "Escribe la dirección del evento"
                    : "Escribe el enlace del evento online");
        }
        evento.setNombre(TextoSeguro.linea(datos.nombre()));
        evento.setResumen(TextoSeguro.linea(datos.resumen()));
        evento.setDescripcion(TextoSeguro.parrafos(datos.descripcion()));
        evento.setVideojuego(videojuegoRepository.findById(datos.videojuegoId())
                .orElseThrow(() -> new SolicitudInvalidaException("El videojuego no existe")));
        evento.setCategoria(categoriaRepository.findById(datos.categoriaId())
                .orElseThrow(() -> new SolicitudInvalidaException("La categoría no existe")));
        evento.setModalidad(datos.modalidad());
        evento.setPais(TextoSeguro.linea(datos.pais()));
        evento.setCiudad(TextoSeguro.linea(datos.ciudad()));
        evento.setLugar(presencial ? TextoSeguro.linea(ubicacion) : null);
        evento.setEnlaceAcceso(presencial ? null : ubicacion);
        evento.setFechaInicio(datos.fechaInicio());
        evento.setOrganizador(TextoSeguro.linea(datos.organizador()));
        evento.setRequisitos(TextoSeguro.parrafos(datos.requisitos()));
        evento.setInscripcion(TextoSeguro.parrafos(datos.inscripcion()));
        evento.setValorEntrada(datos.valorEntrada());
        evento.setCupos(datos.cupos());
        evento.setEstacionamiento(presencial && datos.estacionamiento());
        evento.setLocomocion(presencial && datos.locomocion());
        evento.setComida(presencial && datos.comida());
        evento.setAlojamiento(presencial && datos.alojamiento());
        copiarExpositores(datos.expositores(), evento);
    }

    private void copiarExpositores(List<ExpositorDatos> datos, Evento evento) {
        evento.getExpositores().clear();
        for (ExpositorDatos dato : datos) {
            Expositor expositor = new Expositor();
            expositor.setEvento(evento);
            expositor.setNombre(TextoSeguro.linea(dato.nombre()));
            expositor.setTema(TextoSeguro.linea(dato.tema()));
            expositor.setOrden(evento.getExpositores().size() + 1);
            evento.getExpositores().add(expositor);
        }
    }
}
