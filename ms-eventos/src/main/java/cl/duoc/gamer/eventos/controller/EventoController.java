package cl.duoc.gamer.eventos.controller;

import cl.duoc.gamer.eventos.dto.EventoDatos;
import cl.duoc.gamer.eventos.dto.EventoDetalleResponse;
import cl.duoc.gamer.eventos.dto.EventoResumenResponse;
import cl.duoc.gamer.eventos.dto.FiltroEventosRequest;
import cl.duoc.gamer.eventos.dto.FiltrosResponse;
import cl.duoc.gamer.eventos.dto.PaginaResponse;
import cl.duoc.gamer.eventos.security.UsuarioToken;
import cl.duoc.gamer.eventos.service.EventoService;
import cl.duoc.gamer.eventos.service.PublicacionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
public class EventoController {

    private final EventoService eventoService;
    private final PublicacionService publicacionService;

    @GetMapping("/recientes")
    public List<EventoResumenResponse> recientes(
            @RequestParam(defaultValue = "6") @Min(value = 1, message = "El límite mínimo es 1")
            @Max(value = 12, message = "El límite máximo es 12") int limite) {
        return eventoService.recientes(limite);
    }

    @GetMapping("/populares")
    public List<EventoResumenResponse> populares(
            @RequestParam(defaultValue = "4") @Min(value = 1, message = "El límite mínimo es 1")
            @Max(value = 12, message = "El límite máximo es 12") int limite) {
        return eventoService.populares(limite);
    }

    @GetMapping("/destacados")
    public List<EventoResumenResponse> destacados(
            @RequestParam(defaultValue = "4") @Min(value = 1, message = "El límite mínimo es 1")
            @Max(value = 12, message = "El límite máximo es 12") int limite) {
        return eventoService.destacados(limite);
    }

    @GetMapping("/buscar")
    public PaginaResponse<EventoResumenResponse> buscar(@Valid FiltroEventosRequest filtro,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "La página no puede ser negativa")
            @Max(value = 500, message = "La página máxima es 500") int pagina,
            @RequestParam(defaultValue = "9") @Min(value = 1, message = "El tamaño mínimo es 1")
            @Max(value = 24, message = "El tamaño máximo es 24") int tamano) {
        return eventoService.buscar(filtro, pagina, tamano);
    }

    @GetMapping("/filtros")
    public FiltrosResponse filtros() {
        return eventoService.filtros();
    }

    // Privado: SeguridadConfig exige un token valido para esta ruta
    @GetMapping("/{id}")
    public EventoDetalleResponse detalle(@PathVariable Long id, UsuarioToken usuario) {
        return eventoService.detalle(id, usuario);
    }

    @GetMapping("/mios")
    public List<EventoResumenResponse> mios(UsuarioToken usuario) {
        return publicacionService.mios(usuario);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> publicar(@Valid @RequestBody EventoDatos datos, UsuarioToken usuario) {
        return Map.of("id", publicacionService.publicar(datos, usuario));
    }

    @GetMapping("/{id}/edicion")
    public EventoDatos paraEditar(@PathVariable Long id, UsuarioToken usuario) {
        return publicacionService.paraEditar(id, usuario);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editar(@PathVariable Long id, @Valid @RequestBody EventoDatos datos, UsuarioToken usuario) {
        publicacionService.editar(id, datos, usuario);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, UsuarioToken usuario) {
        publicacionService.eliminar(id, usuario);
    }
}
