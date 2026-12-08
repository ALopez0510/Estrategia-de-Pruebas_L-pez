package ec.udla.pruebas.payments.client;

/** El proveedor respondio 402: el pago fue rechazado (por ejemplo, fondos insuficientes). */
public class PaymentDeclinedException extends RuntimeException {
    private final String code;

    public PaymentDeclinedException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() { return code; }
}
