package ec.udla.pruebas.payments.client;

/** El proveedor respondio 5xx o no contesto a tiempo. */
public class PaymentServiceUnavailableException extends RuntimeException {
    public PaymentServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
