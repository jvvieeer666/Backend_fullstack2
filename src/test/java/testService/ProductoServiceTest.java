
package testService;


import cl.levelupgamer.model.Producto;
import cl.levelupgamer.repository.ProductoRepository;
import cl.levelupgamer.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoService service;

    private Producto crearProducto() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Mouse Gamer");
        producto.setCategoria("Accesorios");
        producto.setPrecio(new BigDecimal("19990"));
        producto.setStock(10);
        producto.setCodigo("MOU001");
        producto.setImagen("mouse.jpg");
        producto.setDescripcion("Mouse gamer RGB");
        return producto;
    }

    @Test
    void listarProductos() {
        when(repository.findAll())
                .thenReturn(List.of(crearProducto()));

        List<Producto> resultado = service.listar();

        assertEquals(1, resultado.size());
        verify(repository).findAll();
    }

    @Test
    void obtenerProductoExistente() {
        Producto producto = crearProducto();

        when(repository.findById(1L))
                .thenReturn(Optional.of(producto));

        Producto resultado = service.obtener(1L);

        assertEquals("Mouse Gamer", resultado.getNombre());
    }

    @Test
    void obtenerProductoInexistente() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> service.obtener(99L));
    }

    @Test
    void crearProductoCorrectamente() {
        Producto producto = crearProducto();

        when(repository.findByCodigoIgnoreCase("MOU001"))
                .thenReturn(Optional.empty());

        when(repository.save(producto))
                .thenReturn(producto);

        Producto resultado = service.crear(producto);

        assertEquals("Mouse Gamer", resultado.getNombre());
        assertNull(producto.getId());

        verify(repository).save(producto);
    }

    @Test
    void noCrearProductoConCodigoRepetido() {
        Producto producto = crearProducto();

        when(repository.findByCodigoIgnoreCase("MOU001"))
                .thenReturn(Optional.of(crearProducto()));

        assertThrows(IllegalArgumentException.class,
                () -> service.crear(producto));

        verify(repository, never()).save(any());
    }

    @Test
    void actualizarProductoCorrectamente() {
        Producto actual = crearProducto();

        Producto datos = crearProducto();
        datos.setNombre("Teclado Gamer");
        datos.setCodigo("TEC001");

        when(repository.findById(1L))
                .thenReturn(Optional.of(actual));

        when(repository.findByCodigoIgnoreCase("TEC001"))
                .thenReturn(Optional.empty());

        when(repository.save(actual))
                .thenReturn(actual);

        Producto resultado = service.actualizar(1L, datos);

        assertEquals("Teclado Gamer", resultado.getNombre());
        assertEquals("TEC001", resultado.getCodigo());

        verify(repository).save(actual);
    }

    @Test
    void noActualizarConCodigoDeOtroProducto() {
        Producto actual = crearProducto();

        Producto otro = crearProducto();
        otro.setId(2L);

        Producto datos = crearProducto();
        datos.setCodigo("OTRO001");

        when(repository.findById(1L))
                .thenReturn(Optional.of(actual));

        when(repository.findByCodigoIgnoreCase("OTRO001"))
                .thenReturn(Optional.of(otro));

        assertThrows(IllegalArgumentException.class,
                () -> service.actualizar(1L, datos));

        verify(repository, never()).save(any());
    }

    @Test
    void eliminarProductoCorrectamente() {
        Producto producto = crearProducto();

        when(repository.findById(1L))
                .thenReturn(Optional.of(producto));

        service.eliminar(1L);

        verify(repository).delete(producto);
    }
}
