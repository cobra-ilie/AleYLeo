package cl.aleyleo.backend.dto;

import java.util.Map;

// Formato común de los errores que devuelve la API.
public record ErrorResponse(int estado, String mensaje, Map<String, String> campos) {}
