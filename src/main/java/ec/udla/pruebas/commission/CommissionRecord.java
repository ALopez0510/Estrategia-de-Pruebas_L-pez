package ec.udla.pruebas.commission;

import java.math.BigDecimal;

public record CommissionRecord(String sellerId, BigDecimal saleAmount, BigDecimal rate, BigDecimal commission) {
}
