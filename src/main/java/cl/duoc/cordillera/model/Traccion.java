package cl.duoc.cordillera.model;

/** Tracción de un SUV. */
public enum Traccion {
    T4X2("4X2", "4x2"),
    T4X4("4X4", "4x4"),
    AWD("AWD", "AWD");

    private final String codigo;
    private final String etiqueta;

    Traccion(String codigo, String etiqueta) {
        this.codigo = codigo;
        this.etiqueta = etiqueta;
    }

    /** @return valor que se guarda en la base de datos. */
    public String getCodigo() {
        return codigo;
    }

    public static Traccion desdeCodigo(String codigo) {
        for (Traccion v : values()) {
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
