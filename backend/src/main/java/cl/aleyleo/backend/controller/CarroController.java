package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.CarroItemResponse;
import cl.aleyleo.backend.dto.CarroRequest;
import cl.aleyleo.backend.service.CarroService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/carro")
public class CarroController {

    private final CarroService carroService;

    public CarroController(CarroService carroService) {
        this.carroService = carroService;
    }

    @GetMapping
    public List<CarroItemResponse> listar(Authentication auth) {
        return carroService.listar(auth.getName());
    }

    // Deja "cantidad" unidades del producto en el carro (0 = lo quita)
    @PutMapping("/{productoId}")
    public List<CarroItemResponse> guardar(@PathVariable Long productoId, @Valid @RequestBody CarroRequest req, Authentication auth) {
        return carroService.guardar(auth.getName(), productoId, req.cantidad());
    }

    @DeleteMapping("/{productoId}")
    public List<CarroItemResponse> quitar(@PathVariable Long productoId, Authentication auth) {
        return carroService.guardar(auth.getName(), productoId, 0);
    }

    @DeleteMapping
    public ResponseEntity<Void> vaciar(Authentication auth) {
        carroService.vaciar(auth.getName(), true);
        return ResponseEntity.noContent().build();
    }
}
