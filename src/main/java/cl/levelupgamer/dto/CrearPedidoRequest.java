package cl.levelupgamer.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CrearPedidoRequest(

        @NotEmpty(message = "El pedido debe contener productos")
        List<@Valid DetallePedidoRequest> productos

) {
}