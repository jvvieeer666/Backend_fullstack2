
package testController;

import cl.levelupgamer.controller.ProductoController;
import cl.levelupgamer.model.Producto;
import cl.levelupgamer.service.ProductoService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoService service;

    @InjectMocks
    private ProductoController controller;

    @Test
    void listarProductos() {
        when(service.listar()).thenReturn(List.of());

        List<Producto> resultado = controller.listar();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(service).listar();
    }

    @Test
    void obtenerProducto() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Mouse Gamer");

        when(service.obtener(1L)).thenReturn(producto);

        Producto resultado = controller.obtener(1L);

        assertEquals("Mouse Gamer", resultado.getNombre());

        verify(service).obtener(1L);
    }

    @Test
    void crearProducto() {
        Producto producto = new Producto();

        when(service.crear(producto)).thenReturn(producto);

        Producto resultado = controller.crear(producto);

        assertSame(producto, resultado);

        verify(service).crear(producto);
    }

    @Test
    void actualizarProducto() {
        Producto producto = new Producto();

        when(service.actualizar(1L, producto)).thenReturn(producto);

        Producto resultado = controller.actualizar(1L, producto);

        assertSame(producto, resultado);

        verify(service).actualizar(1L, producto);
    }

    @Test
    void eliminarProducto() {
        doNothing().when(service).eliminar(1L);

        assertDoesNotThrow(() -> controller.eliminar(1L));

        verify(service).eliminar(1L);
    }
}
