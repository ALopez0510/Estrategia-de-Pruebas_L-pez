package ec.udla.pruebas.commission;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

/**
 * Calcula la comision de una venta segun tramos. El porcentaje del tramo se aplica al monto completo
 * y el resultado se redondea a 2 decimales con HALF_UP (0,005 -> 0,01).
 *
 * <pre>
 *   0      <= monto <  1 000   ->  2,0 %
 *   1 000  <= monto <  5 000   ->  3,5 %
 *   5 000  <= monto < 10 000   ->  5,0 %
 *   10 000 <= monto            ->  7,0 %
 * </pre>
 */
@Service
public class CommissionService {

    public static final List<CommissionTier> TIERS = List.of(
            new CommissionTier(new BigDecimal("0"), new BigDecimal("1000"), new BigDecimal("0.020")),
            new CommissionTier(new BigDecimal("1000"), new BigDecimal("5000"), new BigDecimal("0.035")),
            new CommissionTier(new BigDecimal("5000"), new BigDecimal("10000"), new BigDecimal("0.050")),
            new CommissionTier(new BigDecimal("10000"), null, new BigDecimal("0.070")));

    private final CommissionRecorder recorder;

    public CommissionService(CommissionRecorder recorder) {
        this.recorder = Objects.requireNonNull(recorder);
    }

    public BigDecimal rateFor(BigDecimal saleAmount) {
        validate(saleAmount);
        return TIERS.stream()
                .filter(tier -> tier.contains(saleAmount))
                .findFirst()
                .map(CommissionTier::rate)
                .orElseThrow();
    }

    public BigDecimal calculate(BigDecimal saleAmount) {
        BigDecimal rate = rateFor(saleAmount);
        return saleAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    public CommissionRecord register(String sellerId, BigDecimal saleAmount) {
        if (sellerId == null || sellerId.isBlank()) {
            throw new IllegalArgumentException("El vendedor es obligatorio");
        }
        BigDecimal rate = rateFor(saleAmount);
        BigDecimal commission = saleAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        CommissionRecord record = new CommissionRecord(sellerId, saleAmount, rate, commission);
        recorder.save(record);
        return record;
    }

    private static void validate(BigDecimal saleAmount) {
        if (saleAmount == null) {
            throw new InvalidSaleAmountException("El monto de la venta es obligatorio");
        }
        if (saleAmount.signum() < 0) {
            throw new InvalidSaleAmountException("El monto de la venta no puede ser negativo: " + saleAmount);
        }
    }
}
