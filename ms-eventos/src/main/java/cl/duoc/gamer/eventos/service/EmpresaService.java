package cl.duoc.gamer.eventos.service;

import cl.duoc.gamer.eventos.dto.MarcaRequest;
import cl.duoc.gamer.eventos.dto.MarcaResponse;
import cl.duoc.gamer.eventos.dto.PublicidadRequest;
import cl.duoc.gamer.eventos.dto.PublicidadResponse;
import cl.duoc.gamer.eventos.exception.RecursoNoEncontradoException;
import cl.duoc.gamer.eventos.exception.SolicitudInvalidaException;
import cl.duoc.gamer.eventos.model.Banner;
import cl.duoc.gamer.eventos.model.Evento;
import cl.duoc.gamer.eventos.model.Marca;
import cl.duoc.gamer.eventos.repository.BannerRepository;
import cl.duoc.gamer.eventos.repository.EventoRepository;
import cl.duoc.gamer.eventos.repository.MarcaRepository;
import cl.duoc.gamer.eventos.security.UsuarioToken;
import java.util.HashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Marcas y publicidad de las cuentas de empresa. Cada consulta incluye el id de la empresa que viene en el token
@Slf4j
@Service
@RequiredArgsConstructor
public class EmpresaService {

    static final int MAXIMO_MARCAS = 10;
    static final int MAXIMO_AVISOS = 20;
    // Los avisos contratados se muestran despues de los propios de la plataforma
    private static final int ORDEN_CONTRATADOS = 100;

    private final MarcaRepository marcaRepository;
    private final BannerRepository bannerRepository;
    private final EventoRepository eventoRepository;

    @Transactional(readOnly = true)
    public List<MarcaResponse> marcas(UsuarioToken empresa) {
        return marcaRepository.findByEmpresaIdOrderByNombreAsc(empresa.id()).stream().map(MarcaResponse::desde).toList();
    }

    @Transactional
    public MarcaResponse crearMarca(MarcaRequest datos, UsuarioToken empresa) {
        if (marcaRepository.countByEmpresaId(empresa.id()) >= MAXIMO_MARCAS) {
            throw new SolicitudInvalidaException("Puedes registrar hasta " + MAXIMO_MARCAS + " marcas");
        }
        Marca marca = new Marca();
        marca.setEmpresaId(empresa.id());
        copiar(datos, marca);
        Marca guardada = marcaRepository.save(marca);
        log.info("Empresa {} creo la marca {}", empresa.nombreUsuario(), guardada.getId());
        return MarcaResponse.desde(guardada);
    }

    @Transactional
    public MarcaResponse editarMarca(Long id, MarcaRequest datos, UsuarioToken empresa) {
        Marca marca = buscarMarca(id, empresa);
        copiar(datos, marca);
        bannerRepository.findByContratanteId(id).forEach(banner -> banner.setMarca(marca.getNombre()));
        return MarcaResponse.desde(marca);
    }

    @Transactional
    public void eliminarMarca(Long id, UsuarioToken empresa) {
        Marca marca = buscarMarca(id, empresa);
        bannerRepository.deleteAll(bannerRepository.findByContratanteId(id));
        marcaRepository.delete(marca);
        log.info("Empresa {} elimino la marca {}", empresa.nombreUsuario(), id);
    }

    @Transactional(readOnly = true)
    public List<PublicidadResponse> publicidad(UsuarioToken empresa) {
        return bannerRepository.findByContratanteEmpresaIdOrderByIdDesc(empresa.id()).stream()
                .map(PublicidadResponse::desde).toList();
    }

    @Transactional
    public PublicidadResponse crearPublicidad(PublicidadRequest datos, UsuarioToken empresa) {
        if (bannerRepository.countByContratanteEmpresaId(empresa.id()) >= MAXIMO_AVISOS) {
            throw new SolicitudInvalidaException("Puedes tener hasta " + MAXIMO_AVISOS + " avisos");
        }
        Banner banner = new Banner();
        banner.setOrden(ORDEN_CONTRATADOS);
        copiar(datos, banner, empresa);
        Banner guardado = bannerRepository.save(banner);
        log.info("Empresa {} publico el aviso {}", empresa.nombreUsuario(), guardado.getId());
        return PublicidadResponse.desde(guardado);
    }

    @Transactional
    public PublicidadResponse editarPublicidad(Long id, PublicidadRequest datos, UsuarioToken empresa) {
        Banner banner = buscarBanner(id, empresa);
        copiar(datos, banner, empresa);
        return PublicidadResponse.desde(banner);
    }

    @Transactional
    public void eliminarPublicidad(Long id, UsuarioToken empresa) {
        bannerRepository.delete(buscarBanner(id, empresa));
    }

    private void copiar(MarcaRequest datos, Marca marca) {
        String nombre = TextoSeguro.linea(datos.nombre());
        if (!nombre.equalsIgnoreCase(marca.getNombre())
                && marcaRepository.existsByEmpresaIdAndNombreIgnoreCase(marca.getEmpresaId(), nombre)) {
            throw new SolicitudInvalidaException("Ya registraste una marca con ese nombre");
        }
        List<Evento> eventos = eventoRepository.findAllById(datos.eventos());
        if (eventos.size() != datos.eventos().size()) {
            throw new SolicitudInvalidaException("Alguno de los eventos ya no existe");
        }
        marca.setNombre(nombre);
        marca.setDescripcion(TextoSeguro.linea(datos.descripcion()));
        marca.setEventos(new HashSet<>(eventos));
    }

    private void copiar(PublicidadRequest datos, Banner banner, UsuarioToken empresa) {
        Marca marca = buscarMarca(datos.marcaId(), empresa);
        banner.setContratante(marca);
        banner.setMarca(marca.getNombre());
        banner.setTitulo(TextoSeguro.linea(datos.titulo()));
        banner.setMensaje(TextoSeguro.linea(datos.mensaje()));
        banner.setImagen("img/banners/banner-" + datos.diseno() + ".svg");
        banner.setSecciones(new HashSet<>(datos.secciones()));
        banner.setActivo(datos.activo());
    }

    private Marca buscarMarca(Long id, UsuarioToken empresa) {
        return marcaRepository.findByIdAndEmpresaId(id, empresa.id())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la marca solicitada"));
    }

    private Banner buscarBanner(Long id, UsuarioToken empresa) {
        return bannerRepository.findByIdAndContratanteEmpresaId(id, empresa.id())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el aviso solicitado"));
    }
}
