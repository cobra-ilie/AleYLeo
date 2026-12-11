package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.CambioEstadoRequest;
import cl.aleyleo.backend.dto.PedidoRequest;
import cl.aleyleo.backend.dto.PedidoResponse;
import cl.aleyleo.backend.model.EstadoPedido;
import cl.aleyleo.backend.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Cliente: genera una solicitud desde el carro
    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(auth.getName(), req));
    }

    @GetMapping("/mis-pedidos")
    public List<PedidoResponse> misPedidos(Authentication auth) {
        return pedidoService.misPedidos(auth.getName());
    }

    // Propietaria: todos los pedidos (?estado=GENERADA para filtrar)
    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) EstadoPedido estado) {
        return pedidoService.listar(estado);
    }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id, Authentication auth) {
        boolean esAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return pedidoService.obtener(id, auth.getName(), esAdmin);
    }

    @PutMapping("/{id}/estado")
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest req, Authentication auth) {
        return pedidoService.cambiarEstado(auth.getName(), id, req.estado());
    }
}
