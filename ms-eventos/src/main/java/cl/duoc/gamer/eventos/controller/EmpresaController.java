package cl.duoc.gamer.eventos.controller;

import cl.duoc.gamer.eventos.dto.MarcaRequest;
import cl.duoc.gamer.eventos.dto.MarcaResponse;
import cl.duoc.gamer.eventos.dto.PublicidadRequest;
import cl.duoc.gamer.eventos.dto.PublicidadResponse;
import cl.duoc.gamer.eventos.security.UsuarioToken;
import cl.duoc.gamer.eventos.service.EmpresaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// SeguridadConfig exige el permiso PUBLICIDAD_GESTIONAR en todas estas rutas
@RestController
@RequestMapping("/api/empresa")
@RequiredArgsConstructor
public class EmpresaController {

    private final EmpresaService empresaService;

    @GetMapping("/marcas")
    public List<MarcaResponse> marcas(UsuarioToken empresa) {
        return empresaService.marcas(empresa);
    }

    @PostMapping("/marcas")
    @ResponseStatus(HttpStatus.CREATED)
    public MarcaResponse crearMarca(@Valid @RequestBody MarcaRequest datos, UsuarioToken empresa) {
        return empresaService.crearMarca(datos, empresa);
    }

    @PutMapping("/marcas/{id}")
    public MarcaResponse editarMarca(@PathVariable Long id, @Valid @RequestBody MarcaRequest datos,
            UsuarioToken empresa) {
        return empresaService.editarMarca(id, datos, empresa);
    }

    @DeleteMapping("/marcas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarMarca(@PathVariable Long id, UsuarioToken empresa) {
        empresaService.eliminarMarca(id, empresa);
    }

    @GetMapping("/publicidad")
    public List<PublicidadResponse> publicidad(UsuarioToken empresa) {
        return empresaService.publicidad(empresa);
    }

    @PostMapping("/publicidad")
    @ResponseStatus(HttpStatus.CREATED)
    public PublicidadResponse crearPublicidad(@Valid @RequestBody PublicidadRequest datos, UsuarioToken empresa) {
        return empresaService.crearPublicidad(datos, empresa);
    }

    @PutMapping("/publicidad/{id}")
    public PublicidadResponse editarPublicidad(@PathVariable Long id, @Valid @RequestBody PublicidadRequest datos,
            UsuarioToken empresa) {
        return empresaService.editarPublicidad(id, datos, empresa);
    }

    @DeleteMapping("/publicidad/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarPublicidad(@PathVariable Long id, UsuarioToken empresa) {
        empresaService.eliminarPublicidad(id, empresa);
    }
}
