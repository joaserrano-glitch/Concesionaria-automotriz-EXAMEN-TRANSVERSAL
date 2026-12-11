package cl.duoc.cordillera.model;

/**
 * Automóvil (sedán, hatchback o coupé).
 * <p>
 * Precio final: precio base + $350.000 por gastos de inscripción,
 * más $600.000 adicionales si la transmisión es automática.
 */
public class Automovil extends Vehiculo {

    public static final String TIPO = "Automóvil";
    public static final String PREFIJO = "AUT";
    private static final double GASTOS_INSCRIPCION = 350_000;
    private static final double ADICIONAL_AUTOMATICA = 600_000;

    private Carroceria carroceria;
    private Transmision transmision;

    public Automovil(String codigo, String marca, String modelo, int anio, int kilometraje,
                     double precioBase, Carroceria carroceria, Transmision transmision) {
        super(codigo, marca, modelo, anio, kilometraje, precioBase);
        setCarroceria(carroceria);
        setTransmision(transmision);
    }

    public Carroceria getCarroceria() {
        return carroceria;
    }

    public void setCarroceria(Carroceria carroceria) {
        if (carroceria == null) {
            throw new IllegalArgumentException("Selecciona la carrocería.");
        }
        this.carroceria = carroceria;
    }

    public Transmision getTransmision() {
        return transmision;
    }

    public void setTransmision(Transmision transmision) {
        if (transmision == null) {
            throw new IllegalArgumentException("Selecciona la transmisión.");
        }
        this.transmision = transmision;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getPrefijoCodigo() {
        return PREFIJO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() + GASTOS_INSCRIPCION;
        if (transmision == Transmision.AUTOMATICA) {
            precio += ADICIONAL_AUTOMATICA;
        }
        return precio;
    }

    @Override
    protected String describirCaracteristicas() {
        return "Carrocería: " + carroceria + " · Transmisión: " + transmision;
    }
}
