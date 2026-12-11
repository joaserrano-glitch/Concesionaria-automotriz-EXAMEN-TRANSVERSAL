package cl.duoc.cordillera.model;

/**
 * Camioneta.
 * <p>
 * Precio final: precio base + $450.000 por acondicionamiento comercial,
 * más $700.000 si su capacidad de carga supera los 1.000 kg.
 */
public class Camioneta extends Vehiculo {

    public static final String TIPO = "Camioneta";
    public static final String PREFIJO = "CAM";
    private static final double ACONDICIONAMIENTO_COMERCIAL = 450_000;
    private static final double ADICIONAL_CARGA = 700_000;
    private static final int UMBRAL_CARGA_KG = 1000;

    private TipoCabina tipoCabina;
    private int capacidadCarga;

    public Camioneta(String codigo, String marca, String modelo, int anio, int kilometraje,
                     double precioBase, TipoCabina tipoCabina, int capacidadCarga) {
        super(codigo, marca, modelo, anio, kilometraje, precioBase);
        setTipoCabina(tipoCabina);
        setCapacidadCarga(capacidadCarga);
    }

    public TipoCabina getTipoCabina() {
        return tipoCabina;
    }

    public void setTipoCabina(TipoCabina tipoCabina) {
        if (tipoCabina == null) {
            throw new IllegalArgumentException("Selecciona el tipo de cabina.");
        }
        this.tipoCabina = tipoCabina;
    }

    public int getCapacidadCarga() {
        return capacidadCarga;
    }

    public void setCapacidadCarga(int capacidadCarga) {
        if (capacidadCarga < 500 || capacidadCarga > 1500) {
            throw new IllegalArgumentException("La capacidad de carga debe estar entre 500 y 1.500 kg.");
        }
        this.capacidadCarga = capacidadCarga;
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
        double precio = getPrecioBase() + ACONDICIONAMIENTO_COMERCIAL;
        if (capacidadCarga > UMBRAL_CARGA_KG) {
            precio += ADICIONAL_CARGA;
        }
        return precio;
    }

    @Override
    protected String describirCaracteristicas() {
        return "Cabina: " + tipoCabina + " · Capacidad de carga: " + capacidadCarga + " kg";
    }
}
