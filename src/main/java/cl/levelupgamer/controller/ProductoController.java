
package cl.levelupgamer.controller;

import cl.levelupgamer.model.Producto;
import cl.levelupgamer.service.ProductoService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    // Consultar todos los productos: acceso público
    @GetMapping
    public List<Producto> listar() {
        return service.listar();
    }

    // Consultar producto por ID: acceso público
    @GetMapping("/{id}")
    public Producto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    // Crear producto: ADMIN y VENDEDOR
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public Producto crear(@Valid @RequestBody Producto producto) {
        return service.crear(producto);
    }

    // Actualizar producto: ADMIN y VENDEDOR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public Producto actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Producto producto) {

        return service.actualizar(id, producto);
    }

    // Eliminar producto: solamente ADMIN
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
