package cl.duoc.cordillera.model;

import java.util.regex.Pattern;

/**
 * Cliente de la automotora. Un cliente puede tener varios vehículos asociados
 * (la asociación se guarda en el vehículo, que apunta al RUT del cliente).
 * <p>
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public class Cliente {

    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    /** Acepta el RUT con o sin puntos y guion; lo guarda como 12345678-5. */
    public void setRut(String rut) {
        this.rut = normalizarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !PATRON_TELEFONO.matcher(telefono.trim()).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !PATRON_CORREO.matcher(correo.trim()).matches()) {
            throw new IllegalArgumentException("El correo electrónico no es válido.");
        }
        this.correo = correo.trim();
    }

    /** Valida el RUT (formato y dígito verificador) y lo devuelve como cuerpo-DV. */
    public static String normalizarRut(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String limpio = texto.replace(".", "").replace("-", "").replace(" ", "").toUpperCase();
        if (!limpio.matches("^\\d{7,8}[0-9K]$")) {
            throw new IllegalArgumentException("El RUT no es válido (ejemplo: 12.345.678-5).");
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        if (calcularDv(cuerpo) != dv) {
            throw new IllegalArgumentException("El RUT no es válido: el dígito verificador no coincide.");
        }
        return cuerpo + "-" + dv;
    }

    private static char calcularDv(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
