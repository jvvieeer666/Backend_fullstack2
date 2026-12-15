
package cl.levelupgamer.dto;

import cl.levelupgamer.model.EstadoPedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        String nombreCliente,
        String emailCliente,
        BigDecimal total,
        EstadoPedido estado,
        LocalDateTime fecha,
        List<DetallePedidoResponse> detalles
) {
}

