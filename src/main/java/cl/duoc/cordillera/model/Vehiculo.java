package cl.duoc.cordillera.model;

import java.time.Year;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Datos comunes de todos los vehículos en venta.
 * <p>
 * El identificador (id) vale 0 mientras el registro no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Vehiculo implements Financiable {

    public static final int ANIO_MINIMO = 2015;
    public static final double PRECIO_MINIMO = 5_000_000;
    public static final double PRECIO_MAXIMO = 120_000_000;

    private static final Pattern PATRON_CODIGO = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private int id;
    private String codigo;
    private String marca;
    private String modelo;
    private int anio;
    private int kilometraje;
    private double precioBase;
    private Estado estado = Estado.DISPONIBLE;
    private Cliente cliente;

    protected Vehiculo(String codigo, String marca, String modelo, int anio, int kilometraje, double precioBase) {
        setCodigo(codigo);
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
        setKilometraje(kilometraje);
        setPrecioBase(precioBase);
    }

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    /** Formato: tres letras mayúsculas del segmento, guion y cuatro dígitos (AUT-1024). */
    public void setCodigo(String codigo) {
        String c = codigo == null ? "" : codigo.trim();
        if (!PATRON_CODIGO.matcher(c).matches()) {
            throw new IllegalArgumentException(
                    "El código debe tener tres letras mayúsculas, un guion y cuatro dígitos (ej.: "
                            + getPrefijoCodigo() + "-1024).");
        }
        if (!c.startsWith(getPrefijoCodigo() + "-")) {
            throw new IllegalArgumentException(
                    "El código de un " + getTipo() + " debe comenzar con " + getPrefijoCodigo() + "-.");
        }
        this.codigo = c;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        int actual = Year.now().getValue();
        if (anio < ANIO_MINIMO || anio > actual) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre " + ANIO_MINIMO + " y " + actual + ".");
        }
        this.anio = anio;
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(int kilometraje) {
        if (kilometraje < 0) {
            throw new IllegalArgumentException("El kilometraje no puede ser negativo.");
        }
        this.kilometraje = kilometraje;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase < PRECIO_MINIMO || precioBase > PRECIO_MAXIMO) {
            throw new IllegalArgumentException("El precio base debe estar entre "
                    + formatearPesos(PRECIO_MINIMO) + " y " + formatearPesos(PRECIO_MAXIMO) + ".");
        }
        this.precioBase = precioBase;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    /** @return cliente asociado (null mientras la unidad está Disponible). */
    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    /**
     * Pasa la unidad al siguiente estado (Disponible → Reservado → En facturación → Entregado).
     * Al reservar es obligatorio indicar el cliente; en los demás pasos se ignora ese parámetro.
     */
    public void avanzarEstado(Cliente clienteReserva) {
        Estado siguiente = estado.siguiente();
        if (siguiente == null) {
            throw new IllegalArgumentException("La unidad " + codigo + " ya fue entregada.");
        }
        if (estado == Estado.DISPONIBLE) {
            if (clienteReserva == null) {
                throw new IllegalArgumentException("Debes indicar el cliente para reservar la unidad.");
            }
            this.cliente = clienteReserva;
        }
        this.estado = siguiente;
    }

    /** @return segmento de la unidad: "Automóvil", "SUV" o "Camioneta". */
    public abstract String getTipo();

    /** @return prefijo del código de unidad: AUT, SUV o CAM. */
    public abstract String getPrefijoCodigo();

    /** @return precio final de venta al público, en pesos. */
    public abstract double calcularPrecioFinal();

    /** @return características propias del tipo, para mostrar en la cotización. */
    protected abstract String describirCaracteristicas();

    @Override
    public double calcularPieMinimo() {
        return calcularPrecioFinal() * PORCENTAJE_PIE;
    }

    @Override
    public String generarResumenCotizacion() {
        double precioFinal = calcularPrecioFinal();
        double pie = calcularPieMinimo();
        StringBuilder sb = new StringBuilder();
        sb.append("COTIZACIÓN — CORDILLERA MOTORS\n\n");
        sb.append("Unidad: ").append(codigo).append(" (").append(getTipo()).append(")\n");
        sb.append("Vehículo: ").append(marca).append(" ").append(modelo)
                .append(" ").append(anio).append(" — ")
                .append(String.format(LOCALE_CL, "%,d", kilometraje)).append(" km\n");
        sb.append(describirCaracteristicas()).append("\n\n");
        sb.append("Precio base: ").append(formatearPesos(precioBase)).append("\n");
        sb.append("Precio final al público: ").append(formatearPesos(precioFinal)).append("\n");
        sb.append("Pie mínimo (20%): ").append(formatearPesos(pie)).append("\n");
        sb.append("Saldo a financiar: ").append(formatearPesos(precioFinal - pie)).append("\n\n");
        sb.append("Estado: ").append(estado).append("\n");
        sb.append("Cliente: ").append(cliente == null ? "sin cliente asociado" : cliente);
        return sb.toString();
    }

    public static String formatearPesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }
}
