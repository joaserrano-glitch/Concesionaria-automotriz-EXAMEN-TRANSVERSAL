package cl.duoc.cordillera.model;

/** Tipo de carrocería de un automóvil. */
public enum Carroceria {
    SEDAN("SEDAN", "Sedán"),
    HATCHBACK("HATCHBACK", "Hatchback"),
    COUPE("COUPE", "Coupé");

    private final String codigo;
    private final String etiqueta;

    Carroceria(String codigo, String etiqueta) {
        this.codigo = codigo;
        this.etiqueta = etiqueta;
    }

    /** @return valor que se guarda en la base de datos. */
    public String getCodigo() {
        return codigo;
    }

    public static Carroceria desdeCodigo(String codigo) {
        for (Carroceria v : values()) {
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
