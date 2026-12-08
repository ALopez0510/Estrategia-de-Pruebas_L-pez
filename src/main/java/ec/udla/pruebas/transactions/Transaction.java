package ec.udla.pruebas.transactions;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions") // "transaction" es palabra reservada en varios motores
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false, length = 20)
    private String accountId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionType type;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    protected Transaction() {
        // requerido por JPA
    }

    public Transaction(String accountId, BigDecimal amount, TransactionType type, LocalDateTime occurredAt) {
        this.accountId = accountId;
        this.amount = amount;
        this.type = type;
        this.occurredAt = occurredAt;
    }

    public Long getId() { return id; }
    public String getAccountId() { return accountId; }
    public BigDecimal getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public LocalDateTime getOccurredAt() { return occurredAt; }

    @Override
    public String toString() {
        return "Transaction[" + accountId + ", " + amount + ", " + occurredAt + "]";
    }
}
