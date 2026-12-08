package ec.udla.pruebas.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import ec.udla.pruebas.payments.client.InvalidPaymentRequestException;
import ec.udla.pruebas.payments.client.PaymentClient;
import ec.udla.pruebas.payments.client.PaymentDeclinedException;

/**
 * Contrato del consumidor checkout-service con el proveedor payments-service para POST /payments/authorize.
 * Al pasar, Pact escribe target/pacts/checkout-service-payments-service.json.
 */
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "payments-service", pactVersion = PactSpecVersion.V3)
@DisplayName("Contrato Pact - POST /payments/authorize")
class PaymentAuthorizationPactTest {

    private static final Map<String, String> JSON = Map.of("Content-Type", "application/json");

    @Pact(consumer = "checkout-service")
    RequestResponsePact autorizacionAprobada(PactDslWithProvider builder) {
        return builder
                .given("la tarjeta tok_visa_ok tiene fondos suficientes")
                .uponReceiving("una autorizacion de 150.75 USD con fondos suficientes")
                .path("/payments/authorize")
                .method("POST")
                .headers(JSON)
                .body(new PactDslJsonBody()
                        .stringType("orderId", "ORD-1001")
                        .decimalType("amount", new BigDecimal("150.75"))
                        .stringValue("currency", "USD")
                        .stringValue("cardToken", "tok_visa_ok"))
                .willRespondWith()
                .status(200)
                .headers(JSON)
                .body(new PactDslJsonBody()
                        .stringMatcher("authorizationId", "AUTH-[A-Z0-9]{8}", "AUTH-1A2B3C4D")
                        .stringValue("status", "APPROVED")
                        .decimalType("amount", new BigDecimal("150.75"))
                        .stringValue("currency", "USD"))
                .toPact();
    }

    @Pact(consumer = "checkout-service")
    RequestResponsePact autorizacionRechazadaPorFondos(PactDslWithProvider builder) {
        return builder
                .given("la tarjeta tok_sin_fondos no tiene saldo")
                .uponReceiving("una autorizacion con fondos insuficientes")
                .path("/payments/authorize")
                .method("POST")
                .headers(JSON)
                .body(new PactDslJsonBody()
                        .stringType("orderId", "ORD-1002")
                        .decimalType("amount", new BigDecimal("5000.50"))
                        .stringValue("currency", "USD")
                        .stringValue("cardToken", "tok_sin_fondos"))
                .willRespondWith()
                .status(402)
                .headers(JSON)
                .body(new PactDslJsonBody()
                        .stringValue("code", "INSUFFICIENT_FUNDS")
                        .stringType("message", "La tarjeta no tiene fondos suficientes"))
                .toPact();
    }

    @Pact(consumer = "checkout-service")
    RequestResponsePact autorizacionConMontoInvalido(PactDslWithProvider builder) {
        return builder
                .uponReceiving("una autorizacion con monto negativo")
                .path("/payments/authorize")
                .method("POST")
                .headers(JSON)
                .body(new PactDslJsonBody()
                        .stringType("orderId", "ORD-1003")
                        .decimalType("amount", new BigDecimal("-10.50"))
                        .stringValue("currency", "USD")
                        .stringValue("cardToken", "tok_visa_ok"))
                .willRespondWith()
                .status(422)
                .headers(JSON)
                .body(new PactDslJsonBody()
                        .stringValue("code", "INVALID_AMOUNT")
                        .stringType("message", "El monto debe ser mayor que cero"))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "autorizacionAprobada")
    @DisplayName("Exito: el cliente devuelve la autorizacion aprobada")
    void exitoDevuelveAutorizacionAprobada(MockServer mockServer) {
        // Preparar
        PaymentClient client = new PaymentClient(mockServer.getUrl());
        AuthorizationRequest request = new AuthorizationRequest("ORD-1001", new BigDecimal("150.75"), "USD", "tok_visa_ok");
        // Ejecutar
        AuthorizationResponse response = client.authorize(request);
        // Verificar
        assertThat(response.status()).isEqualTo("APPROVED");
        assertThat(response.authorizationId()).matches("AUTH-[A-Z0-9]{8}");
        assertThat(response.amount()).isEqualByComparingTo("150.75");
    }

    @Test
    @PactTestFor(pactMethod = "autorizacionRechazadaPorFondos")
    @DisplayName("Error 402: el cliente lanza PaymentDeclinedException con el codigo del proveedor")
    void error402LanzaPagoRechazado(MockServer mockServer) {
        PaymentClient client = new PaymentClient(mockServer.getUrl());
        AuthorizationRequest request = new AuthorizationRequest("ORD-1002", new BigDecimal("5000.50"), "USD", "tok_sin_fondos");

        assertThatThrownBy(() -> client.authorize(request))
                .isInstanceOf(PaymentDeclinedException.class)
                .extracting("code").isEqualTo("INSUFFICIENT_FUNDS");
    }

    @Test
    @PactTestFor(pactMethod = "autorizacionConMontoInvalido")
    @DisplayName("Error 422: el cliente lanza InvalidPaymentRequestException")
    void error422LanzaSolicitudInvalida(MockServer mockServer) {
        PaymentClient client = new PaymentClient(mockServer.getUrl());
        AuthorizationRequest request = new AuthorizationRequest("ORD-1003", new BigDecimal("-10.50"), "USD", "tok_visa_ok");

        assertThatThrownBy(() -> client.authorize(request))
                .isInstanceOf(InvalidPaymentRequestException.class)
                .extracting("code").isEqualTo("INVALID_AMOUNT");
    }
}
