package ec.udla.pruebas.payments.client;

/** El proveedor respondio 4xx (distinto de 402): la solicitud no es valida. */
public class InvalidPaymentRequestException extends RuntimeException {
    private final String code;

    public InvalidPaymentRequestException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() { return code; }
}
