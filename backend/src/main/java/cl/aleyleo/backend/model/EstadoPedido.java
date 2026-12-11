package cl.aleyleo.backend.model;

// Estados de una solicitud de compra (los mismos que usa la app móvil).
public enum EstadoPedido {
    GENERADA,
    RECIBIDA,
    EN_PREPARACION,
    FINALIZADA,
    CANCELADA;

    // Indica si se puede pasar de este estado al estado "nuevo".
    public boolean puedeCambiarA(EstadoPedido nuevo) {
        if (this == FINALIZADA || this == CANCELADA) return false;   // Estados finales
        if (nuevo == CANCELADA) return true;                          // Se puede cancelar antes de finalizar
        return nuevo.ordinal() == this.ordinal() + 1;                 // Solo se avanza de a un paso
    }
}
