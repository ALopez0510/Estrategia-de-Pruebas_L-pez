package ec.udla.pruebas.transactions;

import org.junit.jupiter.api.DisplayName;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/** @DataJpaTest reemplaza el DataSource por una base H2 en memoria y hace rollback despues de cada prueba. */
@DataJpaTest
@DisplayName("TransactionRepository en H2 (@DataJpaTest)")
class TransactionRepositoryH2Test extends TransactionRepositoryContract {
}
