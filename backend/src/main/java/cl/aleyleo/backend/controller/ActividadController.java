package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.ActividadResponse;
import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.service.ActividadService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Historial de actividad (solo la propietaria).
@RestController
@RequestMapping("/api/actividad")
public class ActividadController {

    private final ActividadService actividadService;

    public ActividadController(ActividadService actividadService) {
        this.actividadService = actividadService;
    }

    // GET /api/actividad  |  ?accion=COMPRA
    @GetMapping
    public List<ActividadResponse> listar(@RequestParam(required = false) Accion accion) {
        return actividadService.listar(accion);
    }
}
