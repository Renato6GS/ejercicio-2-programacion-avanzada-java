/**
 * Estado en el que se encuentra un préstamo.
 * Solo ACTIVO se considera vigente para el análisis de cartera.
 */
public enum EstadoPrestamo {
    ACTIVO,
    PAGADO,
    MOROSO,
    CANCELADO
}
