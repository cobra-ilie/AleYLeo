package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.ProductoRequest;
import cl.aleyleo.backend.dto.ProductoResponse;
import cl.aleyleo.backend.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // GET /api/productos  |  ?categoriaId=1  |  ?q=greda
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) Long categoriaId,
                                         @RequestParam(required = false) String q) {
        return productoService.listar(categoriaId, q);
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(auth.getName(), req));
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req, Authentication auth) {
        return productoService.actualizar(auth.getName(), id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, Authentication auth) {
        productoService.eliminar(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }

    // Sube la foto del producto (multipart, campo "imagen")
    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductoResponse subirImagen(@PathVariable Long id, @RequestParam("imagen") MultipartFile imagen, Authentication auth) {
        return productoService.subirImagen(auth.getName(), id, imagen);
    }
}
