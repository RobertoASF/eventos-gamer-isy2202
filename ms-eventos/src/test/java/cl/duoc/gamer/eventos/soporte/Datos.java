package cl.duoc.gamer.eventos.soporte;

import cl.duoc.gamer.eventos.model.Banner;
import cl.duoc.gamer.eventos.model.Categoria;
import cl.duoc.gamer.eventos.model.Comentario;
import cl.duoc.gamer.eventos.model.Compartido;
import cl.duoc.gamer.eventos.model.DestinoCompartido;
import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.model.FotoEvento;
import cl.duoc.gamer.eventos.model.Modalidad;
import cl.duoc.gamer.eventos.model.Multimedia;
import cl.duoc.gamer.eventos.model.Seccion;
import cl.duoc.gamer.eventos.model.TipoMultimedia;
import cl.duoc.gamer.eventos.model.Videojuego;
import cl.duoc.gamer.eventos.security.UsuarioToken;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import javax.imageio.ImageIO;

// Datos de ejemplo que comparten las pruebas. Las entidades se entregan sin guardar
public final class Datos {

    public static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 10, 0);
    public static final UsuarioToken VALE = new UsuarioToken(2L, "vale", "Valentina Mora", false);
    public static final UsuarioToken MATI = new UsuarioToken(3L, "mati", "Matías Fuentes", false);
    public static final UsuarioToken ADMIN = new UsuarioToken(1L, "admin", "Administrador Plataforma", true);

    public static final UsuarioToken MARCA = new UsuarioToken(8L, "marca", "Marca SpA", false);
    public static final UsuarioToken OTRA_MARCA = new UsuarioToken(9L, "marca2", "Otra SpA", false);

    private Datos() {
    }

    public static Videojuego videojuego(Long id, String nombre) {
        Videojuego videojuego = new Videojuego();
        videojuego.setId(id);
        videojuego.setNombre(nombre);
        videojuego.setGenero("Shooter");
        return videojuego;
    }

    public static Categoria categoria(Long id, String nombre) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNombre(nombre);
        return categoria;
    }

    public static Evento evento(String nombre, Videojuego videojuego, Categoria categoria) {
        Evento evento = new Evento();
        evento.setNombre(nombre);
        evento.setResumen("Resumen de " + nombre);
        evento.setDescripcion("Descripción de " + nombre);
        evento.setVideojuego(videojuego);
        evento.setCategoria(categoria);
        evento.setModalidad(Modalidad.PRESENCIAL);
        evento.setPais("Chile");
        evento.setCiudad("Concepción");
        evento.setLugar("Gimnasio Municipal");
        evento.setFechaInicio(LocalDateTime.now().plusDays(30));
        evento.setOrganizador("Liga Biobío");
        evento.setRequisitos("Traer mouse");
        evento.setInscripcion("En línea");
        evento.setValorEntrada(5000);
        evento.setCupos(64);
        evento.setInteresados(10);
        evento.setImagenPortada("/img/eventos/evento-01.svg");
        evento.setFechaPublicacion(AHORA);
        return evento;
    }

    public static Evento eventoConId(Long id, String nombre) {
        Evento evento = evento(nombre, videojuego(1L, "Valorant"), categoria(1L, "Torneo"));
        evento.setId(id);
        return evento;
    }

    public static FotoEvento foto(Evento evento, String url, int orden) {
        FotoEvento foto = new FotoEvento();
        foto.setEvento(evento);
        foto.setUrl(url);
        foto.setDescripcion("Foto " + orden);
        foto.setOrden(orden);
        return foto;
    }

    public static Banner banner(String marca, int orden, boolean activo) {
        Banner banner = new Banner();
        banner.setMarca(marca);
        banner.setTitulo("Oferta de " + marca);
        banner.setMensaje("Solo esta semana");
        banner.setImagen("/img/banners/banner-1.svg");
        banner.setOrden(orden);
        banner.setActivo(activo);
        banner.getSecciones().add(Seccion.INICIO);
        return banner;
    }

    public static Comentario comentario(Evento evento, UsuarioToken autor, int puntuacion, LocalDateTime fecha) {
        Comentario comentario = new Comentario();
        comentario.setEvento(evento);
        comentario.setUsuarioId(autor.id());
        comentario.setUsuario(autor.nombreUsuario());
        comentario.setAutor(autor.nombre());
        comentario.setPuntuacion(puntuacion);
        comentario.setTexto("Buen evento");
        comentario.setFechaCreacion(fecha);
        return comentario;
    }

    public static Compartido compartido(Evento evento, UsuarioToken autor, DestinoCompartido destino,
            LocalDateTime fecha) {
        Compartido compartido = new Compartido();
        compartido.setEvento(evento);
        compartido.setUsuarioId(autor.id());
        compartido.setUsuario(autor.nombreUsuario());
        compartido.setAutor(autor.nombre());
        compartido.setDestino(destino);
        compartido.setFechaCreacion(fecha);
        return compartido;
    }

    public static Multimedia multimedia(Evento evento, UsuarioToken autor, byte[] contenido) {
        Multimedia multimedia = new Multimedia();
        multimedia.setEvento(evento);
        multimedia.setUsuarioId(autor.id());
        multimedia.setUsuario(autor.nombreUsuario());
        multimedia.setAutor(autor.nombre());
        multimedia.setTipo(TipoMultimedia.VIDEO);
        multimedia.setTipoContenido("video/webm");
        multimedia.setTamano(contenido.length);
        multimedia.setDescripcion("Final");
        multimedia.setContenido(contenido);
        multimedia.setFechaCreacion(AHORA);
        return multimedia;
    }

    public static byte[] png() {
        try {
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            ImageIO.write(new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB), "png", salida);
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
