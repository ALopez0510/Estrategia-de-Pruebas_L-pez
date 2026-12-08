package ec.udla.pruebas.transactions;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Pruebas comunes del repositorio. Las subclases deciden el motor: H2 en memoria o Postgres con Testcontainers.
 * Asi "la misma prueba" corre en ambos motores sin duplicar codigo.
 */
abstract class TransactionRepositoryContract {

    static final LocalDateTime INICIO = LocalDateTime.of(2026, 12, 1, 0, 0, 0);
    static final LocalDateTime FIN_INCLUSIVO = LocalDateTime.of(2026, 12, 31, 23, 59, 59);
    static final LocalDateTime FIN_EXCLUSIVO = LocalDateTime.of(2027, 1, 1, 0, 0, 0);

    @Autowired
    TransactionRepository repository;

    @BeforeEach
    void cargarDatos() {
        repository.deleteAll(); // cada prueba parte de la misma tabla
        guardar("ACC-1", "10.00", TransactionType.SALE, INICIO.minusSeconds(1));      // fuera: 1 s antes
        guardar("ACC-1", "20.00", TransactionType.SALE, INICIO);                      // borde inicial
        guardar("ACC-1", "30.00", TransactionType.SALE, LocalDateTime.of(2026, 12, 15, 12, 0)); // dentro
        guardar("ACC-1", "5.00", TransactionType.REFUND, LocalDateTime.of(2026, 12, 20, 9, 30)); // dentro (devolucion)
        guardar("ACC-2", "99.00", TransactionType.SALE, LocalDateTime.of(2026, 12, 10, 8, 0)); // dentro, otra cuenta
        guardar("ACC-1", "40.00", TransactionType.SALE, FIN_INCLUSIVO);               // borde final
        guardar("ACC-1", "50.00", TransactionType.SALE, FIN_EXCLUSIVO);               // inicio del siguiente periodo
        guardar("ACC-1", "60.00", TransactionType.SALE, FIN_EXCLUSIVO.plusSeconds(1)); // fuera: despues
    }

    @Test
    @DisplayName("Between incluye ambos bordes y excluye lo que esta fuera")
    void betweenIncluyeAmbosBordes() {
        List<Transaction> result = repository.findByOccurredAtBetweenOrderByOccurredAtAsc(INICIO, FIN_INCLUSIVO);

        assertThat(result).extracting(Transaction::getOccurredAt)
                .containsExactly(INICIO,
                        LocalDateTime.of(2026, 12, 10, 8, 0),
                        LocalDateTime.of(2026, 12, 15, 12, 0),
                        LocalDateTime.of(2026, 12, 20, 9, 30),
                        FIN_INCLUSIVO);
    }

    @Test
    @DisplayName("Between con el mismo instante en ambos extremos devuelve solo ese registro")
    void betweenConInstanteUnico() {
        List<Transaction> result = repository.findByOccurredAtBetweenOrderByOccurredAtAsc(INICIO, INICIO);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAmount()).isEqualByComparingTo("20.00");
    }

    @Test
    @DisplayName("El periodo semiabierto incluye el inicio y excluye el fin")
    void periodoIncluyeInicioYExcluyeFin() {
        List<Transaction> result = repository.findInPeriod(INICIO, FIN_EXCLUSIVO);

        assertThat(result).hasSize(5);
        assertThat(result).extracting(Transaction::getOccurredAt)
                .contains(INICIO, FIN_INCLUSIVO)
                .doesNotContain(INICIO.minusSeconds(1), FIN_EXCLUSIVO, FIN_EXCLUSIVO.plusSeconds(1));
    }

    @Test
    @DisplayName("Periodos consecutivos no se solapan: el borde va solo al periodo siguiente")
    void periodosConsecutivosNoSeSolapan() {
        List<Transaction> diciembre = repository.findInPeriod(INICIO, FIN_EXCLUSIVO);
        List<Transaction> enero = repository.findInPeriod(FIN_EXCLUSIVO, FIN_EXCLUSIVO.plusMonths(1));

        assertThat(diciembre).extracting(Transaction::getOccurredAt).doesNotContain(FIN_EXCLUSIVO);
        assertThat(enero).extracting(Transaction::getOccurredAt)
                .containsExactly(FIN_EXCLUSIVO, FIN_EXCLUSIVO.plusSeconds(1));
    }

    @Test
    @DisplayName("Un registro con microsegundos antes del fin queda dentro del periodo")
    void microsegundosAntesDelFinQuedanDentro() {
        LocalDateTime casiMedianoche = LocalDateTime.of(2026, 12, 31, 23, 59, 59, 999_999_000);
        guardar("ACC-3", "1.00", TransactionType.SALE, casiMedianoche);

        List<Transaction> result = repository.findInPeriod(INICIO, FIN_EXCLUSIVO);

        assertThat(result).extracting(Transaction::getOccurredAt).contains(casiMedianoche);
    }

    @Test
    @DisplayName("Un rango sin datos devuelve una lista vacia")
    void rangoSinDatosDevuelveVacio() {
        List<Transaction> result = repository.findInPeriod(
                LocalDateTime.of(2025, 1, 1, 0, 0), LocalDateTime.of(2025, 2, 1, 0, 0));

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("La suma del periodo cuenta solo ventas de la cuenta, sin devoluciones ni bordes externos")
    void sumaDelPeriodoSoloVentasDeLaCuenta() {
        BigDecimal total = repository.sumSalesInPeriod("ACC-1", INICIO, FIN_EXCLUSIVO);

        assertThat(total).isEqualByComparingTo("90.00"); // 20 + 30 + 40
    }

    @Test
    @DisplayName("La suma de una cuenta sin movimientos es cero")
    void sumaSinMovimientosEsCero() {
        BigDecimal total = repository.sumSalesInPeriod("ACC-999", INICIO, FIN_EXCLUSIVO);

        assertThat(total).isEqualByComparingTo("0");
    }

    private void guardar(String cuenta, String monto, TransactionType tipo, LocalDateTime fecha) {
        repository.saveAndFlush(new Transaction(cuenta, new BigDecimal(monto), tipo, fecha));
    }
}
