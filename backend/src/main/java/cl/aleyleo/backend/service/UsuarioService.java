package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.CambioClaveRequest;
import cl.aleyleo.backend.dto.PerfilRequest;
import cl.aleyleo.backend.dto.UsuarioResponse;
import cl.aleyleo.backend.exception.NegocioException;
import cl.aleyleo.backend.exception.RecursoNoEncontradoException;
import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.model.Usuario;
import cl.aleyleo.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Perfil del usuario conectado y cambio de contraseña.
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActividadService actividadService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                          ActividadService actividadService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.actividadService = actividadService;
    }

    public Usuario buscar(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    public UsuarioResponse obtener(String correo) {
        return UsuarioResponse.desde(buscar(correo));
    }

    public UsuarioResponse actualizarPerfil(String correo, PerfilRequest req) {
        Usuario u = buscar(correo);
        u.setTelefono(req.telefono());
        u.setDireccion(req.direccion().trim());
        usuarioRepository.save(u);
        actividadService.registrar(correo, Accion.EDITAR_PERFIL, "Teléfono " + u.getTelefono() + ", dirección " + u.getDireccion());
        return UsuarioResponse.desde(u);
    }

    // Pide la contraseña actual antes de cambiarla.
    public void cambiarClave(String correo, CambioClaveRequest req) {
        Usuario u = buscar(correo);
        if (!passwordEncoder.matches(req.claveActual(), u.getClave())) {
            throw new NegocioException("La contraseña actual no es correcta");
        }
        u.setClave(passwordEncoder.encode(req.claveNueva()));
        usuarioRepository.save(u);
        actividadService.registrar(correo, Accion.CAMBIO_CLAVE, "Contraseña actualizada");
    }
}
