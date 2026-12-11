package cl.duoc.cordillera.model;

/**
 * SUV.
 * <p>
 * Precio final: precio base + 5% de impuesto por equipamiento,
 * más $850.000 si tiene 3 corridas de asientos.
 */
public class Suv extends Vehiculo {

    public static final String TIPO = "SUV";
    public static final String PREFIJO = "SUV";
    private static final double IMPUESTO_EQUIPAMIENTO = 0.05;
    private static final double ADICIONAL_TRES_CORRIDAS = 850_000;

    private Traccion traccion;
    private int corridasAsientos;

    public Suv(String codigo, String marca, String modelo, int anio, int kilometraje,
               double precioBase, Traccion traccion, int corridasAsientos) {
        super(codigo, marca, modelo, anio, kilometraje, precioBase);
        setTraccion(traccion);
        setCorridasAsientos(corridasAsientos);
    }

    public Traccion getTraccion() {
        return traccion;
    }

    public void setTraccion(Traccion traccion) {
        if (traccion == null) {
            throw new IllegalArgumentException("Selecciona la tracción.");
        }
        this.traccion = traccion;
    }

    public int getCorridasAsientos() {
        return corridasAsientos;
    }

    public void setCorridasAsientos(int corridasAsientos) {
        if (corridasAsientos < 2 || corridasAsientos > 3) {
            throw new IllegalArgumentException("Las corridas de asientos deben ser 2 o 3.");
        }
        this.corridasAsientos = corridasAsientos;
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
        double precio = getPrecioBase() + getPrecioBase() * IMPUESTO_EQUIPAMIENTO;
        if (corridasAsientos == 3) {
            precio += ADICIONAL_TRES_CORRIDAS;
        }
        return Math.round(precio);
    }

    @Override
    protected String describirCaracteristicas() {
        return "Tracción: " + traccion + " · Corridas de asientos: " + corridasAsientos;
    }
}
