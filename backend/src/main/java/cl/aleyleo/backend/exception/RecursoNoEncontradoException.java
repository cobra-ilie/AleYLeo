package cl.aleyleo.backend.exception;

// No existe el registro buscado (responde 404).
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
