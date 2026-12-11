package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.CambioClaveRequest;
import cl.aleyleo.backend.dto.MensajeResponse;
import cl.aleyleo.backend.dto.PerfilRequest;
import cl.aleyleo.backend.dto.UsuarioResponse;
import cl.aleyleo.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// "me" = el usuario dueño del token (auth.getName() es su correo).
@RestController
@RequestMapping("/api/usuarios/me")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public UsuarioResponse obtener(Authentication auth) {
        return usuarioService.obtener(auth.getName());
    }

    @PutMapping
    public UsuarioResponse actualizar(@Valid @RequestBody PerfilRequest req, Authentication auth) {
        return usuarioService.actualizarPerfil(auth.getName(), req);
    }

    @PutMapping("/clave")
    public MensajeResponse cambiarClave(@Valid @RequestBody CambioClaveRequest req, Authentication auth) {
        usuarioService.cambiarClave(auth.getName(), req);
        return new MensajeResponse("Contraseña actualizada");
    }
}
