package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.model.Actividad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActividadRepository extends JpaRepository<Actividad, Long> {
    List<Actividad> findAllByOrderByFechaDesc();
    List<Actividad> findByAccionOrderByFechaDesc(Accion accion);
    List<Actividad> findByCorreoOrderByFechaDesc(String correo);
}
