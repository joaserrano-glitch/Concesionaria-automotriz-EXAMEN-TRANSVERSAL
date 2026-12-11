package cl.duoc.cordillera.model;

/**
 * Estado comercial de una unidad. El orden de las constantes es el orden del proceso de venta.
 */
public enum Estado {
    DISPONIBLE("Disponible"),
    RESERVADO("Reservado"),
    EN_FACTURACION("En facturación"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return el estado que sigue en el proceso, o null si ya es el último (Entregado). */
    public Estado siguiente() {
        int i = ordinal() + 1;
        return i < values().length ? values()[i] : null;
    }

    /** @return valor que se guarda en la base de datos. */
    public String getCodigo() {
        return name();
    }

    public static Estado desdeCodigo(String codigo) {
        return valueOf(codigo);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
