package cl.aleyleo.backend.exception;

// Se rompe una regla del negocio, por ejemplo stock insuficiente (responde 409).
public class NegocioException extends RuntimeException {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
