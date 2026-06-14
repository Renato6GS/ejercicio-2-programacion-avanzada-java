import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Contiene la lógica de análisis de la cartera de préstamos usando Stream API.
 *
 * Demuestra: List, Set, Map, Generics, Predicate, Function, Optional,
 * Stream API, Collectors.groupingBy, Collectors.partitioningBy y
 * Collectors.summarizingDouble.
 */
public class AnalizadorCartera {

    private final List<Prestamo> prestamos;

    // --- Predicate: condiciones reutilizables sobre un préstamo ---
    private static final Predicate<Prestamo> ES_ACTIVO = Prestamo::estaActivo;

    // --- Function: extrae el saldo pendiente de un préstamo ---
    private static final Function<Prestamo, Double> A_SALDO = Prestamo::getSaldoPendiente;

    public AnalizadorCartera(List<Prestamo> prestamos) {
        this.prestamos = prestamos;
    }

    /** Préstamos activos (Predicate + filter). */
    public List<Prestamo> filtrarActivos() {
        return prestamos.stream()
                .filter(ES_ACTIVO)
                .collect(Collectors.toList());
    }

    /** Préstamos cuyo saldo pendiente supera el umbral indicado. */
    public List<Prestamo> filtrarPorSaldoMayorA(double umbral) {
        Predicate<Prestamo> saldoSobreUmbral = p -> A_SALDO.apply(p) > umbral;
        return prestamos.stream()
                .filter(saldoSobreUmbral)
                .collect(Collectors.toList());
    }

    /** Agrupa los préstamos por nivel de riesgo (Collectors.groupingBy). */
    public Map<NivelRiesgo, List<Prestamo>> agruparPorRiesgo() {
        return prestamos.stream()
                .collect(Collectors.groupingBy(Prestamo::getNivelRiesgo));
    }

    /**
     * Particiona la cartera según si el saldo supera el umbral
     * (Collectors.partitioningBy): true = sobre umbral, false = bajo umbral.
     */
    public Map<Boolean, List<Prestamo>> particionarPorSaldo(double umbral) {
        return prestamos.stream()
                .collect(Collectors.partitioningBy(p -> p.getSaldoPendiente() > umbral));
    }

    /**
     * Estadísticas (promedio, mínimo, máximo, suma, cantidad) del saldo
     * pendiente de los préstamos activos (Collectors.summarizingDouble).
     */
    public DoubleSummaryStatistics estadisticasSaldoActivos() {
        return prestamos.stream()
                .filter(ES_ACTIVO)
                .collect(Collectors.summarizingDouble(Prestamo::getSaldoPendiente));
    }

    /** Ordena los préstamos por saldo pendiente de mayor a menor. */
    public List<Prestamo> ordenarPorSaldoDesc() {
        return prestamos.stream()
                .sorted(Comparator.comparingDouble(Prestamo::getSaldoPendiente).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Detecta los códigos de préstamo duplicados.
     * Usa un Set auxiliar: si un código no se puede agregar, ya estaba presente.
     */
    public Set<String> detectarCodigosDuplicados() {
        Set<String> vistos = new HashSet<>();
        Set<String> duplicados = new LinkedHashSet<>();
        for (Prestamo p : prestamos) {
            if (!vistos.add(p.getCodigo())) {
                duplicados.add(p.getCodigo());
            }
        }
        return duplicados;
    }

    /** Busca un préstamo por código y devuelve un Optional (evita null). */
    public Optional<Prestamo> buscarPorCodigo(String codigo) {
        return prestamos.stream()
                .filter(p -> p.getCodigo().equals(codigo))
                .findFirst();
    }

    /** Préstamo activo con mayor saldo pendiente (Optional, puede no existir). */
    public Optional<Prestamo> prestamoConMayorSaldo() {
        return prestamos.stream()
                .filter(ES_ACTIVO)
                .max(Comparator.comparingDouble(Prestamo::getSaldoPendiente));
    }

    /**
     * Método genérico de utilidad: agrupa cualquier lista por una clave
     * obtenida mediante una Function. Demuestra el uso de Generics.
     */
    public static <T, K> Map<K, List<T>> agruparPor(List<T> elementos,
                                                    Function<T, K> clasificador) {
        return elementos.stream()
                .collect(Collectors.groupingBy(clasificador));
    }
}
