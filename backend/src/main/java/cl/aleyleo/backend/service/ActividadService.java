package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.ActividadResponse;
import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.model.Actividad;
import cl.aleyleo.backend.repository.ActividadRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// Registra en la tabla actividad cada acción hecha desde la app.
@Service
public class ActividadService {

    private final ActividadRepository actividadRepository;

    public ActividadService(ActividadRepository actividadRepository) {
        this.actividadRepository = actividadRepository;
    }

    public void registrar(String correo, Accion accion, String detalle) {
        actividadRepository.save(new Actividad(correo, accion, detalle, LocalDateTime.now()));
    }

    // Para la propietaria: todo el historial, o solo una acción (?accion=COMPRA)
    public List<ActividadResponse> listar(Accion accion) {
        List<Actividad> lista = (accion == null)
                ? actividadRepository.findAllByOrderByFechaDesc()
                : actividadRepository.findByAccionOrderByFechaDesc(accion);
        return lista.stream().map(ActividadResponse::desde).toList();
    }
}
