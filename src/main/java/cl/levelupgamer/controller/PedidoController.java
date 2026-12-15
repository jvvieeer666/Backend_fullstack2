
package cl.levelupgamer.controller;

import cl.levelupgamer.dto.CrearPedidoRequest;
import cl.levelupgamer.dto.EstadoPedidoRequest;
import cl.levelupgamer.dto.PedidoResponse;
import cl.levelupgamer.model.Usuario;
import cl.levelupgamer.service.PedidoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "http://localhost:5173")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Crear una compra
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENTE')")
    public PedidoResponse crearPedido(
            @Valid @RequestBody CrearPedidoRequest request,
            @AuthenticationPrincipal Usuario usuario) {

        return pedidoService.crearPedido(request, usuario);
    }

    // Consultar las compras del usuario autenticado
    @GetMapping("/mis-pedidos")
    @PreAuthorize("isAuthenticated()")
    public List<PedidoResponse> listarMisPedidos(
            @AuthenticationPrincipal Usuario usuario) {

        return pedidoService.listarMisPedidos(usuario.getId());
    }

    // Consultar todos los pedidos
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public List<PedidoResponse> listarTodos() {

        return pedidoService.listarTodos();
    }

    // Actualizar el estado de un pedido
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public PedidoResponse actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody EstadoPedidoRequest request) {

        return pedidoService.actualizarEstado(
                id,
                request.estado()
        );
    }
}
