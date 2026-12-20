package cl.duoc.gamer.web.controller;

import cl.duoc.gamer.web.cliente.ClienteEventos;
import cl.duoc.gamer.web.cliente.ClientePublicaciones;
import cl.duoc.gamer.web.cliente.dto.Marca;
import cl.duoc.gamer.web.cliente.dto.Publicidad;
import cl.duoc.gamer.web.modelo.MarcaForm;
import cl.duoc.gamer.web.modelo.PublicidadForm;
import cl.duoc.gamer.web.seguridad.UsuarioSesion;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Panel de las cuentas de empresa: marcas, eventos en los que estaran presentes y publicidad por seccion
@Controller
@RequestMapping("/empresa")
@RequiredArgsConstructor
public class EmpresaController {

    private static final String PANEL = "redirect:/empresa";
    private static final String AVISO = "aviso";

    private final ClientePublicaciones clientePublicaciones;
    private final ClienteEventos clienteEventos;

    @GetMapping
    public String panel(@AuthenticationPrincipal UsuarioSesion empresa,
            @RequestParam(required = false) Long marca, @RequestParam(required = false) Long aviso, Model model) {
        List<Marca> marcas = clientePublicaciones.marcas(empresa.token());
        List<Publicidad> avisos = clientePublicaciones.publicidad(empresa.token());
        // Solo se puede editar lo que esta en las listas de la propia empresa
        marcas.stream().filter(opcion -> opcion.id().equals(marca)).findFirst().ifPresent(elegida -> {
            model.addAttribute("marcaId", marca);
            model.addAttribute("marcaForm", MarcaForm.desde(elegida));
        });
        avisos.stream().filter(opcion -> opcion.id().equals(aviso)).findFirst().ifPresent(elegido -> {
            model.addAttribute("avisoId", aviso);
            model.addAttribute("publicidadForm", PublicidadForm.desde(elegido));
        });
        return mostrar(model, marcas, avisos);
    }

    @PostMapping("/marcas")
    public String guardarMarca(@AuthenticationPrincipal UsuarioSesion empresa,
            @RequestParam(required = false) Long id, @ModelAttribute("marcaForm") MarcaForm formulario,
            BindingResult errores, Model model, RedirectAttributes redireccion) {
        try {
            clientePublicaciones.guardarMarca(id, empresa.token(), formulario);
        } catch (HttpClientErrorException ex) {
            ErroresApi.copiar(ex, errores);
            model.addAttribute("marcaId", id);
            return mostrar(model, empresa);
        }
        redireccion.addFlashAttribute(AVISO, "La marca quedó guardada.");
        return PANEL;
    }

    @PostMapping("/publicidad")
    public String guardarPublicidad(@AuthenticationPrincipal UsuarioSesion empresa,
            @RequestParam(required = false) Long id, @ModelAttribute("publicidadForm") PublicidadForm formulario,
            BindingResult errores, Model model, RedirectAttributes redireccion) {
        try {
            clientePublicaciones.guardarPublicidad(id, empresa.token(), formulario);
        } catch (HttpClientErrorException ex) {
            ErroresApi.copiar(ex, errores);
            model.addAttribute("avisoId", id);
            return mostrar(model, empresa);
        }
        redireccion.addFlashAttribute(AVISO, "La publicidad quedó guardada.");
        return PANEL;
    }

    @PostMapping("/marcas/eliminar")
    public String eliminarMarca(@AuthenticationPrincipal UsuarioSesion empresa, @RequestParam Long id,
            RedirectAttributes redireccion) {
        clientePublicaciones.eliminarMarca(id, empresa.token());
        redireccion.addFlashAttribute(AVISO, "La marca y su publicidad se eliminaron.");
        return PANEL;
    }

    @PostMapping("/publicidad/eliminar")
    public String eliminarPublicidad(@AuthenticationPrincipal UsuarioSesion empresa, @RequestParam Long id,
            RedirectAttributes redireccion) {
        clientePublicaciones.eliminarPublicidad(id, empresa.token());
        redireccion.addFlashAttribute(AVISO, "La publicidad se eliminó.");
        return PANEL;
    }

    private String mostrar(Model model, UsuarioSesion empresa) {
        return mostrar(model, clientePublicaciones.marcas(empresa.token()),
                clientePublicaciones.publicidad(empresa.token()));
    }

    private String mostrar(Model model, List<Marca> marcas, List<Publicidad> avisos) {
        if (!model.containsAttribute("marcaForm")) {
            model.addAttribute("marcaForm", new MarcaForm());
        }
        if (!model.containsAttribute("publicidadForm")) {
            model.addAttribute("publicidadForm", new PublicidadForm());
        }
        model.addAttribute("marcas", marcas);
        model.addAttribute("avisos", avisos);
        model.addAttribute("eventos", clienteEventos.proximos());
        return "empresa";
    }
}
