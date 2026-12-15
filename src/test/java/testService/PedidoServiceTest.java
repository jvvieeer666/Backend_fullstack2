
package testService;

import cl.levelupgamer.dto.CrearPedidoRequest;
import cl.levelupgamer.dto.DetallePedidoRequest;
import cl.levelupgamer.dto.PedidoResponse;
import cl.levelupgamer.model.*;
import cl.levelupgamer.repository.PedidoRepository;
import cl.levelupgamer.repository.ProductoRepository;

import cl.levelupgamer.service.PedidoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidos;

    @Mock
    private ProductoRepository productos;

    @InjectMocks
    private PedidoService service;

    private Usuario crearUsuario() {
        Usuario usuario = new Usuario();
        usuario.setNombre("Juan");
        usuario.setEmail("juan@gmail.com");
        return usuario;
    }

    private Producto crearProducto() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Mouse Gamer");
        producto.setPrecio(new BigDecimal("10000"));
        producto.setStock(10);
        return producto;
    }

    @Test
    void crearPedidoCorrectamente() {
        Usuario usuario = crearUsuario();
        Producto producto = crearProducto();

        CrearPedidoRequest request = new CrearPedidoRequest(
                List.of(new DetallePedidoRequest(1L, 2))
        );

        when(productos.findById(1L)).thenReturn(Optional.of(producto));

        when(pedidos.save(any(Pedido.class))).thenAnswer(invocation -> {
            Pedido pedido = invocation.getArgument(0);
            return pedido;
        });

        PedidoResponse respuesta = service.crearPedido(request, usuario);

        assertNotNull(respuesta);
        assertEquals(new BigDecimal("20000"), respuesta.total());
        assertEquals(8, producto.getStock());
        assertEquals(EstadoPedido.PENDIENTE, respuesta.estado());

        verify(pedidos).save(any(Pedido.class));
    }

    @Test
    void crearPedidoSinUsuario() {
        CrearPedidoRequest request = new CrearPedidoRequest(List.of());

        assertThrows(
                ResponseStatusException.class,
                () -> service.crearPedido(request, null)
        );

        verify(pedidos, never()).save(any());
    }

    @Test
    void crearPedidoConProductoInexistente() {
        Usuario usuario = crearUsuario();

        CrearPedidoRequest request = new CrearPedidoRequest(
                List.of(new DetallePedidoRequest(99L, 1))
        );

        when(productos.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> service.crearPedido(request, usuario)
        );
    }

    @Test
    void crearPedidoConStockInsuficiente() {
        Usuario usuario = crearUsuario();
        Producto producto = crearProducto();
        producto.setStock(1);

        CrearPedidoRequest request = new CrearPedidoRequest(
                List.of(new DetallePedidoRequest(1L, 2))
        );

        when(productos.findById(1L)).thenReturn(Optional.of(producto));

        assertThrows(
                ResponseStatusException.class,
                () -> service.crearPedido(request, usuario)
        );
    }

    @Test
    void crearPedidoConProductoRepetido() {
        Usuario usuario = crearUsuario();

        CrearPedidoRequest request = new CrearPedidoRequest(
                List.of(
                        new DetallePedidoRequest(1L, 1),
                        new DetallePedidoRequest(1L, 2)
                )
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.crearPedido(request, usuario)
        );

        verify(productos, times(1)).findById(1L);
    }

    @Test
    void listarMisPedidos() {
        when(pedidos.findByUsuarioIdOrderByFechaDesc(1L))
                .thenReturn(List.of());

        List<PedidoResponse> respuesta = service.listarMisPedidos(1L);

        assertNotNull(respuesta);
        assertTrue(respuesta.isEmpty());
    }

    @Test
    void listarTodosLosPedidos() {
        when(pedidos.findAllByOrderByFechaDesc())
                .thenReturn(List.of());

        List<PedidoResponse> respuesta = service.listarTodos();

        assertNotNull(respuesta);
        assertTrue(respuesta.isEmpty());
    }

    @Test
    void actualizarEstadoDePedido() {
        Usuario usuario = crearUsuario();

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setTotal(BigDecimal.ZERO);

        when(pedidos.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidos.save(any(Pedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PedidoResponse respuesta = service.actualizarEstado(
                1L,
                EstadoPedido.CONFIRMADO
        );

        assertEquals(EstadoPedido.CONFIRMADO, respuesta.estado());
        verify(pedidos).save(pedido);
    }

    @Test
    void actualizarPedidoInexistente() {
        when(pedidos.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> service.actualizarEstado(99L, EstadoPedido.CONFIRMADO)
        );
    }

    @Test
    void actualizarEstadoNulo() {
        Usuario usuario = crearUsuario();
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setEstado(EstadoPedido.PENDIENTE);

        when(pedidos.findById(1L)).thenReturn(Optional.of(pedido));

        assertThrows(
                ResponseStatusException.class,
                () -> service.actualizarEstado(1L, null)
        );
    }

    @Test
    void noPermiteActualizarPedidoCancelado() {
        Usuario usuario = crearUsuario();
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setEstado(EstadoPedido.CANCELADO);

        when(pedidos.findById(1L)).thenReturn(Optional.of(pedido));

        assertThrows(
                ResponseStatusException.class,
                () -> service.actualizarEstado(1L, EstadoPedido.CONFIRMADO)
        );
    }
}
