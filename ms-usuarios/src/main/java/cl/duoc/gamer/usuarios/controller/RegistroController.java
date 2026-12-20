package cl.duoc.gamer.usuarios.controller;

import cl.duoc.gamer.usuarios.dto.RegistroEmpresaRequest;
import cl.duoc.gamer.usuarios.dto.RegistroRequest;
import cl.duoc.gamer.usuarios.dto.UsuarioResponse;
import cl.duoc.gamer.usuarios.service.RegistroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/registro")
@RequiredArgsConstructor
public class RegistroController {

    private final RegistroService registroService;

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse usuario(@Valid @RequestBody RegistroRequest datos) {
        return registroService.registrar(datos);
    }

    @PostMapping("/empresas")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse empresa(@Valid @RequestBody RegistroEmpresaRequest datos) {
        return registroService.registrarEmpresa(datos);
    }
}
