package ec.udla.pruebas.payments.provider;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/** Saldos disponibles por token de tarjeta (simulado en memoria). */
@Component
public class CardAccountStore {
    private final Map<String, BigDecimal> balances = new ConcurrentHashMap<>();

    public void setBalance(String cardToken, BigDecimal balance) {
        balances.put(cardToken, balance);
    }

    public Optional<BigDecimal> balanceOf(String cardToken) {
        return Optional.ofNullable(balances.get(cardToken));
    }

    public void clear() {
        balances.clear();
    }
}
