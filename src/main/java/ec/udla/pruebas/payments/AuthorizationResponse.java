package ec.udla.pruebas.payments;

import java.math.BigDecimal;

public record AuthorizationResponse(String authorizationId, String status, BigDecimal amount, String currency) {
}
