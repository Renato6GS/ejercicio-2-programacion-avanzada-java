import java.util.Objects;

/**
 * Representa un préstamo de la cartera.
 *
 * Cada préstamo contiene: código, cliente, monto original, saldo pendiente,
 * tasa de interés, plazo (en meses), nivel de riesgo y estado.
 */
public class Prestamo {

    private final String codigo;
    private final String cliente;
    private final double montoOriginal;
    private final double saldoPendiente;
    private final double tasaInteres;   // porcentaje anual, ej. 12.5
    private final int plazoMeses;
    private final NivelRiesgo nivelRiesgo;
    private final EstadoPrestamo estado;

    public Prestamo(String codigo,
                    String cliente,
                    double montoOriginal,
                    double saldoPendiente,
                    double tasaInteres,
                    int plazoMeses,
                    NivelRiesgo nivelRiesgo,
                    EstadoPrestamo estado) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.montoOriginal = montoOriginal;
        this.saldoPendiente = saldoPendiente;
        this.tasaInteres = tasaInteres;
        this.plazoMeses = plazoMeses;
        this.nivelRiesgo = nivelRiesgo;
        this.estado = estado;
    }

    // ----- Getters -----
    public String getCodigo()            { return codigo; }
    public String getCliente()           { return cliente; }
    public double getMontoOriginal()     { return montoOriginal; }
    public double getSaldoPendiente()    { return saldoPendiente; }
    public double getTasaInteres()       { return tasaInteres; }
    public int getPlazoMeses()           { return plazoMeses; }
    public NivelRiesgo getNivelRiesgo()  { return nivelRiesgo; }
    public EstadoPrestamo getEstado()    { return estado; }

    /** Un préstamo está activo cuando su estado es ACTIVO. */
    public boolean estaActivo() {
        return estado == EstadoPrestamo.ACTIVO;
    }

    /**
     * Igualdad basada únicamente en el código del préstamo.
     * Permite usar Set para detectar/eliminar duplicados por código.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Prestamo otro)) return false;
        return Objects.equals(codigo, otro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return String.format(
                "%-6s | %-8s | monto: %,10.2f | saldo: %,10.2f | tasa: %5.2f%% | %3d meses | %-5s | %s",
                codigo, cliente, montoOriginal, saldoPendiente,
                tasaInteres, plazoMeses, nivelRiesgo, estado);
    }
}
