package cl.duoc.gamer.usuarios.controller;

import cl.duoc.gamer.usuarios.dto.PerfilRequest;
import cl.duoc.gamer.usuarios.dto.PerfilResponse;
import cl.duoc.gamer.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// La cuenta se toma del id que trae el token, nunca de un parametro. No se usa el nombre de usuario porque
// se puede cambiar y otra persona podria tomar el anterior
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class PerfilController {

    private final UsuarioService usuarioService;

    @GetMapping("/perfil")
    public PerfilResponse perfil(@AuthenticationPrincipal(expression = "claims['uid']") Long id) {
        return usuarioService.perfil(id);
    }

    @PutMapping("/perfil")
    public PerfilResponse actualizar(@AuthenticationPrincipal(expression = "claims['uid']") Long id,
            @Valid @RequestBody PerfilRequest datos) {
        return usuarioService.actualizar(id, datos);
    }
}
