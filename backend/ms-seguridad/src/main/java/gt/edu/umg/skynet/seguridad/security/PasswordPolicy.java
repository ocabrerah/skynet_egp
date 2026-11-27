package gt.edu.umg.skynet.seguridad.security;

import gt.edu.umg.skynet.seguridad.error.ReglaNegocioException;

import java.util.regex.Pattern;

/**
 * Politica de contrasenas (RF-04 / REQ-014):
 * minimo 8 caracteres, una mayuscula, una minuscula, un numero y un simbolo.
 */
public final class PasswordPolicy {

    public static final String DESCRIPCION =
            "La contrasena debe tener al menos 8 caracteres, una mayuscula, una minuscula, un numero y un simbolo";

    private static final Pattern PATRON =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])(?!.*\\s).{8,72}$");

    private PasswordPolicy() {
    }

    public static boolean esValida(String password) {
        return password != null && PATRON.matcher(password).matches();
    }

    public static void validar(String password) {
        if (!esValida(password)) {
            throw new ReglaNegocioException(DESCRIPCION);
        }
    }
}
