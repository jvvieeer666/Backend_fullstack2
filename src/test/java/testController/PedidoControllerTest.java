
package testController;

import cl.levelupgamer.controller.PedidoController;
import cl.levelupgamer.dto.CrearPedidoRequest;
import cl.levelupgamer.dto.EstadoPedidoRequest;
import cl.levelupgamer.dto.PedidoResponse;
import cl.levelupgamer.model.EstadoPedido;
import cl.levelupgamer.model.Usuario;
import cl.levelupgamer.service.PedidoService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    @Mock
    private PedidoService pedidoService;

    @InjectMocks
    private PedidoController controller;

    @Test
    void crearPedido() {
        CrearPedidoRequest request = mock(CrearPedidoRequest.class);
        Usuario usuario = new Usuario();
        PedidoResponse respuesta = mock(PedidoResponse.class);

        when(pedidoService.crearPedido(request, usuario))
                .thenReturn(respuesta);

        assertSame(respuesta, controller.crearPedido(request, usuario));

        verify(pedidoService).crearPedido(request, usuario);
    }

    @Test
    void listarMisPedidos() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        when(pedidoService.listarMisPedidos(1L))
                .thenReturn(List.of());

        List<PedidoResponse> resultado =
                controller.listarMisPedidos(usuario);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(pedidoService).listarMisPedidos(1L);
    }

    @Test
    void listarTodosLosPedidos() {
        when(pedidoService.listarTodos()).thenReturn(List.of());

        List<PedidoResponse> resultado = controller.listarTodos();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(pedidoService).listarTodos();
    }

    @Test
    void actualizarEstadoPedido() {
        EstadoPedidoRequest request = mock(EstadoPedidoRequest.class);
        PedidoResponse respuesta = mock(PedidoResponse.class);

        when(request.estado()).thenReturn(EstadoPedido.CONFIRMADO);

        when(pedidoService.actualizarEstado(
                1L, EstadoPedido.CONFIRMADO
        )).thenReturn(respuesta);

        assertSame(respuesta, controller.actualizarEstado(1L, request));

        verify(pedidoService).actualizarEstado(
                1L, EstadoPedido.CONFIRMADO
        );
    }
}
