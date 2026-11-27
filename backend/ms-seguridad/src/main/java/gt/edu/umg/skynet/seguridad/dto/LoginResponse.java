package gt.edu.umg.skynet.seguridad.dto;

public record LoginResponse(String token, String tipo, long expiraEn, UsuarioDto usuario) {}
