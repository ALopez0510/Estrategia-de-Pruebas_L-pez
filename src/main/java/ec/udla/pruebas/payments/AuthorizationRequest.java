package ec.udla.pruebas.payments;

import java.math.BigDecimal;

public record AuthorizationRequest(String orderId, BigDecimal amount, String currency, String cardToken) {
}
