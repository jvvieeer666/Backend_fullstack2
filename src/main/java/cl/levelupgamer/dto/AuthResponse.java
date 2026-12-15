package cl.levelupgamer.dto;

public record AuthResponse(
    String token,
    String refreshToken,
    String tipo,
    String nombre,
    String email,
    String rol
) {}