package cl.duoc.cordillera.model;

/** Tipo de cabina de una camioneta. */
public enum TipoCabina {
    SIMPLE("SIMPLE", "Simple"),
    DOBLE("DOBLE", "Doble");

    private final String codigo;
    private final String etiqueta;

    TipoCabina(String codigo, String etiqueta) {
        this.codigo = codigo;
        this.etiqueta = etiqueta;
    }

    /** @return valor que se guarda en la base de datos. */
    public String getCodigo() {
        return codigo;
    }

    public static TipoCabina desdeCodigo(String codigo) {
        for (TipoCabina v : values()) {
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
