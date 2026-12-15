
package cl.levelupgamer.dto;

import cl.levelupgamer.model.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record EstadoPedidoRequest(

        @NotNull(message = "El estado es obligatorio")
        EstadoPedido estado

) {
}
