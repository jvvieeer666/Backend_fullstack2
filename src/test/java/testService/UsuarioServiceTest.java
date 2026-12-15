
package testService;

import cl.levelupgamer.dto.AuthResponse;
import cl.levelupgamer.dto.LoginRequest;
import cl.levelupgamer.dto.RegistroRequest;
import cl.levelupgamer.model.Rol;
import cl.levelupgamer.model.Usuario;
import cl.levelupgamer.repository.UsuarioRepository;
import cl.levelupgamer.security.JwtService;
import cl.levelupgamer.service.UsuarioService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UsuarioService service;

    @Test
    void registrarUsuarioCorrectamente() {
        RegistroRequest request = new RegistroRequest(
                " Juan ", "JUAN@gmail.com", "123456"
        );

        when(repository.existsByEmailIgnoreCase("JUAN@gmail.com"))
                .thenReturn(false);
        when(encoder.encode("123456")).thenReturn("passwordEncriptada");
        when(jwtService.generarToken(any(Usuario.class))).thenReturn("token");
        when(jwtService.generarRefreshToken(any(Usuario.class))).thenReturn("refresh");

        AuthResponse respuesta = service.registrar(request);

        assertNotNull(respuesta);
        verify(repository).save(any(Usuario.class));
        verify(encoder).encode("123456");
    }

    @Test
    void registrarCorreoExistente() {
        RegistroRequest request = new RegistroRequest(
                "Juan", "juan@gmail.com", "123456"
        );

        when(repository.existsByEmailIgnoreCase("juan@gmail.com"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void iniciarSesionCorrectamente() {
        LoginRequest request = new LoginRequest(
                "JUAN@gmail.com", "123456"
        );

        Usuario usuario = new Usuario();
        usuario.setNombre("Juan");
        usuario.setEmail("juan@gmail.com");
        usuario.setRol(Rol.CLIENTE);

        when(repository.findByEmailIgnoreCase("JUAN@gmail.com"))
                .thenReturn(Optional.of(usuario));
        when(jwtService.generarToken(usuario)).thenReturn("token");
        when(jwtService.generarRefreshToken(usuario)).thenReturn("refresh");

        AuthResponse respuesta = service.login(request);

        assertNotNull(respuesta);
        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));
    }

    @Test
    void loginConUsuarioInexistente() {
        LoginRequest request = new LoginRequest(
                "nadie@gmail.com", "123456"
        );

        when(repository.findByEmailIgnoreCase("nadie@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.login(request)
        );
    }

    @Test
    void refrescarTokenCorrectamente() {
        Usuario usuario = new Usuario();
        usuario.setNombre("Juan");
        usuario.setEmail("juan@gmail.com");
        usuario.setRol(Rol.CLIENTE);

        when(jwtService.esRefreshTokenValido("refresh"))
                .thenReturn(true);
        when(jwtService.extraerEmail("refresh"))
                .thenReturn("juan@gmail.com");
        when(repository.findByEmailIgnoreCase("juan@gmail.com"))
                .thenReturn(Optional.of(usuario));
        when(jwtService.generarToken(usuario)).thenReturn("token");
        when(jwtService.generarRefreshToken(usuario)).thenReturn("refreshNuevo");

        AuthResponse respuesta = service.refrescarToken("refresh");

        assertNotNull(respuesta);
    }

    @Test
    void refrescarTokenInvalido() {
        when(jwtService.esRefreshTokenValido("incorrecto"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.refrescarToken("incorrecto")
        );
    }

    @Test
    void refrescarTokenSinUsuario() {
        when(jwtService.esRefreshTokenValido("refresh"))
                .thenReturn(true);
        when(jwtService.extraerEmail("refresh"))
                .thenReturn("nadie@gmail.com");
        when(repository.findByEmailIgnoreCase("nadie@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.refrescarToken("refresh")
        );
    }
}
