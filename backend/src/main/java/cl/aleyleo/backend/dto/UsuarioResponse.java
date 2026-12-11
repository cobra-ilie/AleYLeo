package cl.aleyleo.backend.dto;

import cl.aleyleo.backend.model.Usuario;

// Datos del usuario que se envían a la app (NUNCA la contraseña).
public record UsuarioResponse(Long id, String nombre, String correo, String telefono, String direccion, String rol) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getTelefono(), u.getDireccion(), u.getRol().name());
    }
}
