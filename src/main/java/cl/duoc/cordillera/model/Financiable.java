package cl.duoc.cordillera.model;

/**
 * Comportamiento de financiamiento que implementan todos los tipos de vehículo.
 */
public interface Financiable {

    /** Porcentaje del precio final que se exige como pie (20%). */
    double PORCENTAJE_PIE = 0.20;

    /** @return pie mínimo exigido: 20% del precio final, en pesos. */
    double calcularPieMinimo();

    /** @return texto con el resumen de la cotización de la unidad. */
    String generarResumenCotizacion();
}
