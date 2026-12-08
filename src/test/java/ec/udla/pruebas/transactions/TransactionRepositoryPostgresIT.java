package ec.udla.pruebas.transactions;

import org.junit.jupiter.api.DisplayName;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/**
 * Las mismas pruebas del contrato, ahora sobre un Postgres real levantado con Testcontainers.
 * replace = NONE evita que Spring cambie el DataSource por H2; @ServiceConnection inyecta URL, usuario y clave.
 * Con una base que no es embebida, Spring Boot no crea el esquema por defecto (ddl-auto = none), por eso se
 * pide create-drop de forma explicita. En un proyecto real esto lo haria una migracion con Flyway o Liquibase.
 */
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@DisplayName("TransactionRepository en Postgres (Testcontainers)")
class TransactionRepositoryPostgresIT extends TransactionRepositoryContract {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse(System.getProperty("pg.image", "postgres:16-alpine"))
                    .asCompatibleSubstituteFor("postgres"));
}
