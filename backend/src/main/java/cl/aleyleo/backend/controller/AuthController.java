package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.AuthResponse;
import cl.aleyleo.backend.dto.LoginRequest;
import cl.aleyleo.backend.dto.MensajeResponse;
import cl.aleyleo.backend.dto.RegistroRequest;
import cl.aleyleo.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registro(@Valid @RequestBody RegistroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(req));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    // Requiere token: registra el cierre de sesión en el historial.
    @PostMapping("/logout")
    public MensajeResponse logout(Authentication auth) {
        authService.logout(auth.getName());
        return new MensajeResponse("Sesión cerrada");
    }
}
