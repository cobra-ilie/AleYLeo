package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.ProductoResponse;
import cl.aleyleo.backend.service.FavoritoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favoritos")
public class FavoritoController {

    private final FavoritoService favoritoService;

    public FavoritoController(FavoritoService favoritoService) {
        this.favoritoService = favoritoService;
    }

    @GetMapping
    public List<ProductoResponse> listar(Authentication auth) {
        return favoritoService.listar(auth.getName());
    }

    @PostMapping("/{productoId}")
    public ResponseEntity<Void> agregar(@PathVariable Long productoId, Authentication auth) {
        favoritoService.agregar(auth.getName(), productoId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{productoId}")
    public ResponseEntity<Void> quitar(@PathVariable Long productoId, Authentication auth) {
        favoritoService.quitar(auth.getName(), productoId);
        return ResponseEntity.noContent().build();
    }
}
