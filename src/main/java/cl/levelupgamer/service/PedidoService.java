
package cl.levelupgamer.service;

import cl.levelupgamer.dto.CrearPedidoRequest;
import cl.levelupgamer.dto.DetallePedidoRequest;
import cl.levelupgamer.dto.DetallePedidoResponse;
import cl.levelupgamer.dto.PedidoResponse;
import cl.levelupgamer.model.DetallePedido;
import cl.levelupgamer.model.EstadoPedido;
import cl.levelupgamer.model.Pedido;
import cl.levelupgamer.model.Producto;
import cl.levelupgamer.model.Usuario;
import cl.levelupgamer.repository.PedidoRepository;
import cl.levelupgamer.repository.ProductoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;

    public PedidoService(
            PedidoRepository pedidos,
            ProductoRepository productos) {
        this.pedidos = pedidos;
        this.productos = productos;
    }

    @Transactional
    public PedidoResponse crearPedido(
            CrearPedidoRequest request,
            Usuario usuario) {

        if (usuario == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesión para comprar"
            );
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setEstado(EstadoPedido.PENDIENTE);

        BigDecimal total = BigDecimal.ZERO;
        Set<Long> idsProcesados = new HashSet<>();

        for (DetallePedidoRequest item : request.productos()) {

            if (!idsProcesados.add(item.productoId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No se permiten productos repetidos"
                );
            }

            Producto producto = productos.findById(item.productoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Producto no encontrado: " + item.productoId()
                    ));

            int cantidad = item.cantidad();

            if (producto.getStock() == null ||
                    producto.getStock() < cantidad) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para: " + producto.getNombre()
                );
            }

            BigDecimal subtotal = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(cantidad));

            DetallePedido detalle = new DetallePedido();
            detalle.setProducto(producto);
            detalle.setNombreProducto(producto.getNombre());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);

            pedido.agregarDetalle(detalle);

            producto.setStock(producto.getStock() - cantidad);

            total = total.add(subtotal);
        }

        pedido.setTotal(total);

        Pedido guardado = pedidos.save(pedido);

        return convertirRespuesta(guardado);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarMisPedidos(Long usuarioId) {
        return pedidos.findByUsuarioIdOrderByFechaDesc(usuarioId)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidos.findAllByOrderByFechaDesc()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional
    public PedidoResponse actualizarEstado(
            Long pedidoId,
            EstadoPedido nuevoEstado) {

        Pedido pedido = pedidos.findById(pedidoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido no encontrado"
                ));

        if (nuevoEstado == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado es obligatorio"
            );
        }

        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pedido ya está cancelado"
            );
        }

        if (nuevoEstado == EstadoPedido.CANCELADO) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                Producto producto = detalle.getProducto();
                producto.setStock(
                        producto.getStock() + detalle.getCantidad()
                );
            }
        }

        pedido.setEstado(nuevoEstado);

        return convertirRespuesta(pedidos.save(pedido));
    }

    private PedidoResponse convertirRespuesta(Pedido pedido) {

        List<DetallePedidoResponse> detalles =
                pedido.getDetalles().stream()
                        .map(detalle -> new DetallePedidoResponse(
                                detalle.getProducto().getId(),
                                detalle.getNombreProducto(),
                                detalle.getCantidad(),
                                detalle.getPrecioUnitario(),
                                detalle.getSubtotal()
                        ))
                        .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getUsuario().getNombre(),
                pedido.getUsuario().getEmail(),
                pedido.getTotal(),
                pedido.getEstado(),
                pedido.getFecha(),
                detalles
        );
    }
}
