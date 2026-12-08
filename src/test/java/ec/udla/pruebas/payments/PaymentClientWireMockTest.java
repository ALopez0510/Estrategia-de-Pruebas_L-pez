package ec.udla.pruebas.payments;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import ec.udla.pruebas.payments.client.PaymentClient;
import ec.udla.pruebas.payments.client.PaymentDeclinedException;
import ec.udla.pruebas.payments.client.PaymentServiceUnavailableException;

/** WireMock simula la API de pagos para probar como reacciona el consumidor ante cada respuesta. */
@DisplayName("PaymentClient con la API simulada en WireMock")
class PaymentClientWireMockTest {

    @RegisterExtension
    static WireMockExtension api = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private PaymentClient client;
    private final AuthorizationRequest request =
            new AuthorizationRequest("ORD-2001", new BigDecimal("80.00"), "USD", "tok_visa_ok");

    @BeforeEach
    void setUp() {
        client = new PaymentClient(api.baseUrl(), Duration.ofMillis(500));
    }

    @Test
    @DisplayName("Respuesta 200: devuelve la autorizacion y envia el JSON esperado")
    void respuesta200DevuelveAutorizacion() {
        // Preparar
        api.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(aResponse().withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"authorizationId":"AUTH-7F3K9Q2M","status":"APPROVED","amount":80.00,"currency":"USD"}
                                """)));
        // Ejecutar
        AuthorizationResponse response = client.authorize(request);
        // Verificar
        assertThat(response.authorizationId()).isEqualTo("AUTH-7F3K9Q2M");
        assertThat(response.status()).isEqualTo("APPROVED");
        api.verify(1, postRequestedFor(urlEqualTo("/payments/authorize"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson("""
                        {"orderId":"ORD-2001","amount":80.00,"currency":"USD","cardToken":"tok_visa_ok"}
                        """)));
    }

    @Test
    @DisplayName("Respuesta 402: lanza PaymentDeclinedException con el codigo y mensaje del proveedor")
    void respuesta402LanzaPagoRechazado() {
        api.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(aResponse().withStatus(402)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"code":"INSUFFICIENT_FUNDS","message":"La tarjeta no tiene fondos suficientes"}
                                """)));

        assertThatThrownBy(() -> client.authorize(request))
                .isInstanceOf(PaymentDeclinedException.class)
                .hasMessage("La tarjeta no tiene fondos suficientes")
                .extracting("code").isEqualTo("INSUFFICIENT_FUNDS");
    }

    @Test
    @DisplayName("Respuesta 503: lanza PaymentServiceUnavailableException")
    void respuesta503LanzaServicioNoDisponible() {
        api.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(aResponse().withStatus(503)));

        assertThatThrownBy(() -> client.authorize(request))
                .isInstanceOf(PaymentServiceUnavailableException.class)
                .hasMessageContaining("503");
    }

    @Test
    @DisplayName("Respuesta lenta (2 s) supera el timeout de 500 ms y se informa como no disponible")
    void respuestaLentaSuperaTimeout() {
        api.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(aResponse().withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"authorizationId\":\"AUTH-LENTO001\",\"status\":\"APPROVED\"}")
                        .withFixedDelay(2000)));

        assertThatThrownBy(() -> client.authorize(request))
                .isInstanceOf(PaymentServiceUnavailableException.class)
                .hasMessageContaining("no respondio a tiempo");
    }
}
