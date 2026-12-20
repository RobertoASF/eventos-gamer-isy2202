package cl.duoc.gamer.web.controller;

import cl.duoc.gamer.web.cliente.ClienteEventos;
import cl.duoc.gamer.web.cliente.ClienteUsuarios;
import cl.duoc.gamer.web.cliente.dto.Perfil;
import cl.duoc.gamer.web.modelo.PerfilForm;
import cl.duoc.gamer.web.seguridad.RenovadorTokens;
import cl.duoc.gamer.web.seguridad.UsuarioSesion;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class PerfilController {

    private static final String VISTA = "perfil";

    private final ClienteUsuarios clienteUsuarios;
    private final ClienteEventos clienteEventos;
    private final RenovadorTokens renovador;

    @GetMapping("/perfil")
    public String ver(@AuthenticationPrincipal UsuarioSesion usuario, Model model) {
        Perfil perfil = clienteUsuarios.perfil(usuario.token());
        model.addAttribute("form", PerfilForm.desde(perfil));
        return mostrar(model);
    }

    @PostMapping("/perfil")
    public String guardar(@AuthenticationPrincipal UsuarioSesion usuario,
            @ModelAttribute("form") PerfilForm formulario, BindingResult errores, HttpSession sesion, Model model,
            RedirectAttributes redireccion) {
        try {
            clienteUsuarios.actualizarPerfil(usuario.token(), formulario);
        } catch (HttpClientErrorException ex) {
            ErroresApi.copiar(ex, errores);
            return mostrar(model);
        }
        // El nombre viaja en el token: se pide uno nuevo para que el sitio muestre el cambio de inmediato
        renovador.renovar(sesion, true);
        redireccion.addFlashAttribute("aviso", "Tu perfil quedó actualizado.");
        return "redirect:/perfil";
    }

    private String mostrar(Model model) {
        model.addAttribute("videojuegos", clienteEventos.filtros().videojuegos());
        return VISTA;
    }
}
