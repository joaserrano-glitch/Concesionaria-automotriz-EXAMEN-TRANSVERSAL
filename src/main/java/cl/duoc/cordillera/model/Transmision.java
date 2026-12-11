package cl.duoc.cordillera.model;

/** Transmisión de un automóvil. */
public enum Transmision {
    MANUAL("MANUAL", "Manual"),
    AUTOMATICA("AUTOMATICA", "Automática");

    private final String codigo;
    private final String etiqueta;

    Transmision(String codigo, String etiqueta) {
        this.codigo = codigo;
        this.etiqueta = etiqueta;
    }

    /** @return valor que se guarda en la base de datos. */
    public String getCodigo() {
        return codigo;
    }

    public static Transmision desdeCodigo(String codigo) {
        for (Transmision v : values()) {
            if (v.codigo.equals(codigo)) {
                return v;
            }
        }
        throw new IllegalArgumentException("Valor no reconocido: " + codigo);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
