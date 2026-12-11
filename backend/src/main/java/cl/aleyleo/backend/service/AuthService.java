package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.AuthResponse;
import cl.aleyleo.backend.dto.LoginRequest;
import cl.aleyleo.backend.dto.RegistroRequest;
import cl.aleyleo.backend.dto.UsuarioResponse;
import cl.aleyleo.backend.exception.CredencialesInvalidasException;
import cl.aleyleo.backend.exception.NegocioException;
import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.model.Rol;
import cl.aleyleo.backend.model.Usuario;
import cl.aleyleo.backend.repository.UsuarioRepository;
import cl.aleyleo.backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ActividadService actividadService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, ActividadService actividadService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.actividadService = actividadService;
    }

    // Registro de clientes (la propietaria se crea en DataInitializer).
    public AuthResponse registrar(RegistroRequest req) {
        String correo = req.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new NegocioException("Ya existe una cuenta con ese correo");
        }
        Usuario usuario = new Usuario(req.nombre().trim(), correo, passwordEncoder.encode(req.clave()),
                req.telefono(), req.direccion().trim(), Rol.CLIENTE);
        usuarioRepository.save(usuario);
        actividadService.registrar(correo, Accion.REGISTRO, "Cuenta nueva: " + usuario.getNombre());
        return respuesta(usuario);
    }

    public AuthResponse login(LoginRequest req) {
        String correo = req.correo().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByCorreo(correo).orElse(null);
        if (usuario == null || !passwordEncoder.matches(req.clave(), usuario.getClave())) {
            actividadService.registrar(correo, Accion.LOGIN_FALLIDO, "Correo o contraseña incorrectos");
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos");
        }
        actividadService.registrar(correo, Accion.LOGIN_EXITOSO, "Inicio de sesión como " + usuario.getRol());
        return respuesta(usuario);
    }

    public void logout(String correo) {
        actividadService.registrar(correo, Accion.LOGOUT, "Cierre de sesión");
    }

    private AuthResponse respuesta(Usuario u) {
        String token = jwtService.generarToken(u.getCorreo(), u.getRol().name());
        return new AuthResponse(token, UsuarioResponse.desde(u));
    }
}
