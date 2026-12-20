package cl.duoc.gamer.web.controller;

import cl.duoc.gamer.web.cliente.ClienteEventos;
import cl.duoc.gamer.web.cliente.ClientePublicaciones;
import cl.duoc.gamer.web.modelo.EventoForm;
import cl.duoc.gamer.web.seguridad.UsuarioSesion;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Publicar y administrar los eventos propios
@Controller
@RequiredArgsConstructor
public class PublicacionController {

    private static final String MIS_EVENTOS = "redirect:/mis-eventos";
    private static final String AVISO = "aviso";

    private final ClientePublicaciones clientePublicaciones;
    private final ClienteEventos clienteEventos;

    @GetMapping("/mis-eventos")
    public String lista(@AuthenticationPrincipal UsuarioSesion usuario, Model model) {
        model.addAttribute("eventos", clientePublicaciones.misEventos(usuario.token()));
        return "mis-eventos";
    }

    @GetMapping("/publicar")
    public String nuevo(Model model) {
        return mostrar(new EventoForm(), null, model);
    }

    @PostMapping("/publicar")
    public String publicar(@AuthenticationPrincipal UsuarioSesion usuario,
            @ModelAttribute("form") EventoForm formulario, BindingResult errores, Model model,
            RedirectAttributes redireccion) {
        redireccion.addFlashAttribute(AVISO, "Tu evento quedó publicado. Ábrelo para agregar fotos y videos.");
        return guardar(null, usuario, formulario, errores, model);
    }

    @GetMapping("/mis-eventos/{id}/editar")
    public String editar(@PathVariable Long id, @AuthenticationPrincipal UsuarioSesion usuario, Model model) {
        return mostrar(clientePublicaciones.evento(id, usuario.token()), id, model);
    }

    @PostMapping("/mis-eventos/{id}/editar")
    public String actualizar(@PathVariable Long id, @AuthenticationPrincipal UsuarioSesion usuario,
            @ModelAttribute("form") EventoForm formulario, BindingResult errores, Model model,
            RedirectAttributes redireccion) {
        redireccion.addFlashAttribute(AVISO, "Los cambios del evento quedaron guardados.");
        return guardar(id, usuario, formulario, errores, model);
    }

    @PostMapping("/mis-eventos/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @AuthenticationPrincipal UsuarioSesion usuario,
            RedirectAttributes redireccion) {
        clientePublicaciones.eliminarEvento(id, usuario.token());
        redireccion.addFlashAttribute(AVISO, "El evento se eliminó.");
        return MIS_EVENTOS;
    }

    private String guardar(Long id, UsuarioSesion usuario, EventoForm formulario, BindingResult errores, Model model) {
        formulario.quitarFilasVacias();
        if (!errores.hasErrors()) {
            try {
                clientePublicaciones.guardarEvento(id, usuario.token(), formulario);
                return MIS_EVENTOS;
            } catch (HttpClientErrorException ex) {
                ErroresApi.copiar(ex, errores);
            }
        }
        return mostrar(formulario, id, model);
    }

    private String mostrar(EventoForm formulario, Long id, Model model) {
        formulario.completarFilas();
        model.addAttribute("form", formulario);
        model.addAttribute("id", id);
        model.addAttribute("opciones", clienteEventos.filtros());
        return "publicar";
    }
}
