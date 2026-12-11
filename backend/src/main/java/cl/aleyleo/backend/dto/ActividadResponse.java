package cl.aleyleo.backend.dto;

import cl.aleyleo.backend.model.Actividad;

import java.time.ZoneId;

public record ActividadResponse(Long id, String correo, String accion, String detalle, Long fecha) {

    public static ActividadResponse desde(Actividad a) {
        long millis = a.getFecha().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return new ActividadResponse(a.getId(), a.getCorreo(), a.getAccion().name(), a.getDetalle(), millis);
    }
}
