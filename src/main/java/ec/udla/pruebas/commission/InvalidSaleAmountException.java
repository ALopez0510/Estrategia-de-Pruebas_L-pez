package ec.udla.pruebas.commission;

public class InvalidSaleAmountException extends IllegalArgumentException {
    public InvalidSaleAmountException(String message) {
        super(message);
    }
}
