package ec.udla.pruebas.payments.client;

import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

import ec.udla.pruebas.payments.AuthorizationRequest;
import ec.udla.pruebas.payments.AuthorizationResponse;
import ec.udla.pruebas.payments.PaymentError;

/**
 * Cliente del consumidor (checkout-service) para el endpoint POST /payments/authorize del proveedor
 * (payments-service). Traduce los codigos HTTP a excepciones de dominio.
 */
public class PaymentClient {

    private final RestClient restClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public PaymentClient(String baseUrl) {
        this(baseUrl, Duration.ofSeconds(2));
    }

    public PaymentClient(String baseUrl, Duration readTimeout) {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(readTimeout);
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public AuthorizationResponse authorize(AuthorizationRequest request) {
        try {
            return restClient.post()
                    .uri("/payments/authorize")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .onStatus(status -> status.value() == HttpStatus.PAYMENT_REQUIRED.value(), (req, res) -> {
                        PaymentError error = readError(res);
                        throw new PaymentDeclinedException(error.code(), error.message());
                    })
                    .onStatus(status -> status.is4xxClientError(), (req, res) -> {
                        PaymentError error = readError(res);
                        throw new InvalidPaymentRequestException(error.code(), error.message());
                    })
                    .onStatus(status -> status.is5xxServerError(), (req, res) -> {
                        throw new PaymentServiceUnavailableException(
                                "El servicio de pagos respondio " + res.getStatusCode().value(), null);
                    })
                    .body(AuthorizationResponse.class);
        } catch (ResourceAccessException e) {
            throw new PaymentServiceUnavailableException("El servicio de pagos no respondio a tiempo", e);
        }
    }

    private PaymentError readError(ClientHttpResponse response) throws IOException {
        return mapper.readValue(response.getBody(), PaymentError.class);
    }
}
