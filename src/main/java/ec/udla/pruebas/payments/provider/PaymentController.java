package ec.udla.pruebas.payments.provider;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.udla.pruebas.payments.AuthorizationRequest;
import ec.udla.pruebas.payments.AuthorizationResponse;
import ec.udla.pruebas.payments.PaymentError;

/**
 * Lado proveedor (payments-service) simplificado. Existe para demostrar la verificacion del contrato Pact;
 * en un sistema real viviria en otro repositorio.
 */
@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final CardAccountStore accounts;

    public PaymentController(CardAccountStore accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/authorize")
    public ResponseEntity<?> authorize(@RequestBody AuthorizationRequest request) {
        if (request.amount() == null || request.amount().signum() <= 0) {
            return ResponseEntity.unprocessableEntity()
                    .body(new PaymentError("INVALID_AMOUNT", "El monto debe ser mayor que cero"));
        }
        BigDecimal balance = accounts.balanceOf(request.cardToken()).orElse(BigDecimal.ZERO);
        if (balance.compareTo(request.amount()) < 0) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                    .body(new PaymentError("INSUFFICIENT_FUNDS", "La tarjeta no tiene fondos suficientes"));
        }
        accounts.setBalance(request.cardToken(), balance.subtract(request.amount()));
        String authorizationId = "AUTH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return ResponseEntity.ok(new AuthorizationResponse(authorizationId, "APPROVED",
                request.amount(), request.currency()));
    }
}
