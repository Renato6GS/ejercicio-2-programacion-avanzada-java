import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Actividad T2 - Semana 5
 * Pipeline con Stream API para análisis de una cartera de préstamos:
 * estadísticas, agrupaciones por riesgo y reporte resumen.
 */
public class Main {

    private static final double UMBRAL_SALDO = 10_000.0;

    public static void main(String[] args) {
        // 1) Almacenar los préstamos en una colección adecuada (List).
        List<Prestamo> prestamos = crearCartera();
        AnalizadorCartera analizador = new AnalizadorCartera(prestamos);

        encabezado("CARTERA DE PRÉSTAMOS (datos de entrada)");
        prestamos.forEach(p -> System.out.println("  " + p));
        System.out.printf("  Total de registros cargados: %d%n", prestamos.size());

        // 2) Filtrar préstamos activos.
        encabezado("PRÉSTAMOS ACTIVOS");
        List<Prestamo> activos = analizador.filtrarActivos();
        activos.forEach(p -> System.out.println("  " + p));
        System.out.printf("  Activos: %d de %d%n", activos.size(), prestamos.size());

        // 3) Filtrar préstamos con saldo pendiente mayor a un umbral.
        encabezado("SALDO PENDIENTE MAYOR A " + dinero(UMBRAL_SALDO));
        analizador.filtrarPorSaldoMayorA(UMBRAL_SALDO)
                .forEach(p -> System.out.println("  " + p));

        // 4) Agrupar préstamos por nivel de riesgo (Collectors.groupingBy).
        encabezado("AGRUPACIÓN POR NIVEL DE RIESGO");
        Map<NivelRiesgo, List<Prestamo>> porRiesgo = analizador.agruparPorRiesgo();
        porRiesgo.forEach((riesgo, lista) -> {
            System.out.printf("  Riesgo %s -> %d préstamo(s)%n", riesgo, lista.size());
            lista.forEach(p -> System.out.println("      " + p));
        });

        // 5) Partición por saldo (Collectors.partitioningBy).
        encabezado("PARTICIÓN POR SALDO (umbral " + dinero(UMBRAL_SALDO) + ")");
        Map<Boolean, List<Prestamo>> particion = analizador.particionarPorSaldo(UMBRAL_SALDO);
        System.out.printf("  Sobre el umbral: %d%n", particion.get(true).size());
        System.out.printf("  Bajo el umbral : %d%n", particion.get(false).size());

        // 6) Estadísticas del saldo de los activos (Collectors.summarizingDouble).
        encabezado("ESTADÍSTICAS DE SALDO (préstamos activos)");
        DoubleSummaryStatistics stats = analizador.estadisticasSaldoActivos();
        System.out.printf("  Cantidad : %d%n", stats.getCount());
        System.out.printf("  Suma     : %s%n", dinero(stats.getSum()));
        System.out.printf("  Promedio : %s%n", dinero(stats.getAverage()));
        System.out.printf("  Mínimo   : %s%n", dinero(stats.getCount() == 0 ? 0 : stats.getMin()));
        System.out.printf("  Máximo   : %s%n", dinero(stats.getCount() == 0 ? 0 : stats.getMax()));

        // 7) Ordenar préstamos por saldo pendiente de mayor a menor.
        encabezado("PRÉSTAMOS ORDENADOS POR SALDO (mayor a menor)");
        analizador.ordenarPorSaldoDesc()
                .forEach(p -> System.out.println("  " + p));

        // 8) Detectar préstamos duplicados por código (Set).
        encabezado("DETECCIÓN DE CÓDIGOS DUPLICADOS");
        Set<String> duplicados = analizador.detectarCodigosDuplicados();
        if (duplicados.isEmpty()) {
            System.out.println("  No se encontraron códigos duplicados.");
        } else {
            System.out.println("  Códigos duplicados: " + duplicados);
        }

        // 9) Uso de Optional: búsquedas que pueden no existir.
        encabezado("BÚSQUEDAS CON OPTIONAL");
        mostrarBusqueda(analizador, "P-002");
        mostrarBusqueda(analizador, "P-999");

        Optional<Prestamo> mayor = analizador.prestamoConMayorSaldo();
        System.out.println("  Préstamo activo con mayor saldo: "
                + mayor.map(Prestamo::toString).orElse("No disponible"));

        // Reporte resumen final.
        reporteResumen(analizador, porRiesgo, stats, duplicados);
    }

    /** Cartera simulada. Incluye un código duplicado (P-003) a propósito. */
    private static List<Prestamo> crearCartera() {
        List<Prestamo> cartera = new ArrayList<>();
        cartera.add(new Prestamo("P-001", "Ana",   15000, 12000.50, 12.5, 24, NivelRiesgo.MEDIO, EstadoPrestamo.ACTIVO));
        cartera.add(new Prestamo("P-002", "Luis",  30000, 28500.00, 18.0, 36, NivelRiesgo.ALTO,  EstadoPrestamo.ACTIVO));
        cartera.add(new Prestamo("P-003", "Maria", 8000,   3200.75,  9.5, 12, NivelRiesgo.BAJO,  EstadoPrestamo.ACTIVO));
        cartera.add(new Prestamo("P-004", "Jorge", 50000, 47000.00, 20.0, 48, NivelRiesgo.ALTO,  EstadoPrestamo.MOROSO));
        cartera.add(new Prestamo("P-005", "Sofia", 12000,     0.00, 10.0, 18, NivelRiesgo.BAJO,  EstadoPrestamo.PAGADO));
        cartera.add(new Prestamo("P-006", "Diego", 22000, 18750.20, 15.0, 30, NivelRiesgo.MEDIO, EstadoPrestamo.ACTIVO));
        cartera.add(new Prestamo("P-007", "Elena", 5000,   4500.00,  8.0, 12, NivelRiesgo.BAJO,  EstadoPrestamo.CANCELADO));
        // Duplicado intencional por código (cliente distinto) para la detección:
        cartera.add(new Prestamo("P-003", "Pedro", 8000,   3200.75,  9.5, 12, NivelRiesgo.BAJO,  EstadoPrestamo.ACTIVO));
        return cartera;
    }

    private static void mostrarBusqueda(AnalizadorCartera analizador, String codigo) {
        Optional<Prestamo> resultado = analizador.buscarPorCodigo(codigo);
        System.out.printf("  Búsqueda %s: %s%n",
                codigo,
                resultado.map(p -> "encontrado -> " + p.getCliente())
                         .orElse("no encontrado"));
    }

    private static void reporteResumen(AnalizadorCartera analizador,
                                       Map<NivelRiesgo, List<Prestamo>> porRiesgo,
                                       DoubleSummaryStatistics stats,
                                       Set<String> duplicados) {
        encabezado("REPORTE RESUMEN EJECUTIVO");
        System.out.printf("  Préstamos activos        : %d%n", analizador.filtrarActivos().size());
        System.out.printf("  Saldo total (activos)    : %s%n", dinero(stats.getSum()));
        System.out.printf("  Saldo promedio (activos) : %s%n", dinero(stats.getAverage()));
        System.out.println("  Distribución por riesgo  :");
        porRiesgo.forEach((riesgo, lista) ->
                System.out.printf("      - %-5s : %d préstamo(s)%n", riesgo, lista.size()));
        System.out.printf("  Códigos duplicados       : %s%n",
                duplicados.isEmpty() ? "ninguno" : duplicados.toString());
        System.out.println("=".repeat(70));
    }

    // ----- Utilidades de formato -----
    private static void encabezado(String titulo) {
        System.out.println();
        System.out.println("=".repeat(70));
        System.out.println(" " + titulo);
        System.out.println("=".repeat(70));
    }

    private static String dinero(double valor) {
        return String.format("$%,.2f", valor);
    }
}
