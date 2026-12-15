
package testController;

import cl.levelupgamer.controller.AuthController;
import cl.levelupgamer.dto.AuthResponse;
import cl.levelupgamer.dto.LoginRequest;
import cl.levelupgamer.dto.RegistroRequest;
import cl.levelupgamer.service.UsuarioService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UsuarioService service;

    @InjectMocks
    private AuthController controller;

    @Test
    void registrarUsuario() {
        RegistroRequest request = mock(RegistroRequest.class);
        AuthResponse respuesta = mock(AuthResponse.class);

        when(service.registrar(request)).thenReturn(respuesta);

        assertSame(respuesta, controller.registrar(request));

        verify(service).registrar(request);
    }

    @Test
    void iniciarSesion() {
        LoginRequest request = mock(LoginRequest.class);
        AuthResponse respuesta = mock(AuthResponse.class);

        when(service.login(request)).thenReturn(respuesta);

        assertSame(respuesta, controller.login(request));

        verify(service).login(request);
    }

    @Test
    void refrescarToken() {
        AuthResponse respuesta = mock(AuthResponse.class);

        when(service.refrescarToken("refresh123"))
                .thenReturn(respuesta);

        AuthResponse resultado = controller.refresh(
                Map.of("refreshToken", "refresh123")
        );

        assertSame(respuesta, resultado);
        verify(service).refrescarToken("refresh123");
    }
}
