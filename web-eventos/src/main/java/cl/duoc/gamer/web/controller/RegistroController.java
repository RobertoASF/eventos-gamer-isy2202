package cl.duoc.gamer.web.controller;

import cl.duoc.gamer.web.cliente.ClienteUsuarios;
import cl.duoc.gamer.web.modelo.RegistroForm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.HttpClientErrorException;

@Controller
@RequiredArgsConstructor
public class RegistroController {

    private static final String VISTA = "registro";

    private final ClienteUsuarios clienteUsuarios;

    @GetMapping("/registro")
    public String usuario(@ModelAttribute("registro") RegistroForm formulario, Model model) {
        return mostrar(model, false);
    }

    @GetMapping("/registro/empresa")
    public String empresa(@ModelAttribute("registro") RegistroForm formulario, Model model) {
        return mostrar(model, true);
    }

    @PostMapping("/registro")
    public String crearUsuario(@ModelAttribute("registro") RegistroForm formulario, BindingResult errores,
            Model model) {
        return crear(formulario, errores, model, false);
    }

    @PostMapping("/registro/empresa")
    public String crearEmpresa(@ModelAttribute("registro") RegistroForm formulario, BindingResult errores,
            Model model) {
        return crear(formulario, errores, model, true);
    }

    private String crear(RegistroForm formulario, BindingResult errores, Model model, boolean empresa) {
        if (formulario.getPassword() == null || !formulario.getPassword().equals(formulario.getConfirmacion())) {
            errores.rejectValue("confirmacion", "distinta", "Las contraseñas no coinciden");
            return mostrar(model, empresa);
        }
        try {
            clienteUsuarios.registrar(formulario, empresa);
            return "redirect:/login?registrado";
        } catch (HttpClientErrorException ex) {
            ErroresApi.copiar(ex, errores);
            return mostrar(model, empresa);
        }
    }

    private String mostrar(Model model, boolean empresa) {
        model.addAttribute("empresa", empresa);
        return VISTA;
    }
}
