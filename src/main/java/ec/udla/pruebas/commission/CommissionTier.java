package ec.udla.pruebas.commission;

import java.math.BigDecimal;

/**
 * Tramo de comision: aplica a montos en [desde, hasta). Si hasta es null, el tramo no tiene tope.
 */
public record CommissionTier(BigDecimal from, BigDecimal to, BigDecimal rate) {

    public boolean contains(BigDecimal amount) {
        boolean aboveLower = amount.compareTo(from) >= 0;
        boolean belowUpper = to == null || amount.compareTo(to) < 0;
        return aboveLower && belowUpper;
    }
}
