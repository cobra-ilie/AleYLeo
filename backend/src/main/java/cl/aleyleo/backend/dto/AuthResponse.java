package cl.aleyleo.backend.dto;

// Respuesta del login y del registro: el token JWT y los datos del usuario.
public record AuthResponse(String token, UsuarioResponse usuario) {}
