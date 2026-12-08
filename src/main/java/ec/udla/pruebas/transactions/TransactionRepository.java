package ec.udla.pruebas.transactions;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /** Rango cerrado [from, to]: Spring Data traduce "Between" a BETWEEN, que incluye ambos bordes. */
    List<Transaction> findByOccurredAtBetweenOrderByOccurredAtAsc(LocalDateTime from, LocalDateTime to);

    /** Rango semiabierto [from, toExclusive): el que conviene para periodos (dias, meses) sin solaparse. */
    @Query("""
            select t from Transaction t
            where t.occurredAt >= :from and t.occurredAt < :toExclusive
            order by t.occurredAt asc
            """)
    List<Transaction> findInPeriod(@Param("from") LocalDateTime from,
                                   @Param("toExclusive") LocalDateTime toExclusive);

    /** Total vendido por una cuenta en el periodo [from, toExclusive); devuelve 0 si no hay datos. */
    @Query("""
            select coalesce(sum(t.amount), 0) from Transaction t
            where t.accountId = :accountId
              and t.type = ec.udla.pruebas.transactions.TransactionType.SALE
              and t.occurredAt >= :from and t.occurredAt < :toExclusive
            """)
    BigDecimal sumSalesInPeriod(@Param("accountId") String accountId,
                                @Param("from") LocalDateTime from,
                                @Param("toExclusive") LocalDateTime toExclusive);
}
