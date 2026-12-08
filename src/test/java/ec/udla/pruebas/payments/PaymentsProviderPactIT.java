package ec.udla.pruebas.payments;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import ec.udla.pruebas.payments.provider.CardAccountStore;

/**
 * Verificacion del lado proveedor: levanta payments-service en un puerto aleatorio y reproduce contra el
 * cada interaccion del archivo generado por el consumidor. Los metodos @State preparan los datos de cada caso.
 * En un equipo real el archivo se descargaria de un Pact Broker (@PactBroker) en lugar de una carpeta.
 */
@Provider("payments-service")
@PactFolder("target/pacts")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaymentsProviderPactIT {

    @LocalServerPort
    int port;

    @Autowired
    CardAccountStore accounts;

    @BeforeEach
    void apuntarAlProveedor(PactVerificationContext context) {
        accounts.clear();
        context.setTarget(new HttpTestTarget("localhost", port));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verificarInteraccion(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("la tarjeta tok_visa_ok tiene fondos suficientes")
    void tarjetaConFondos() {
        accounts.setBalance("tok_visa_ok", new BigDecimal("1000.00"));
    }

    @State("la tarjeta tok_sin_fondos no tiene saldo")
    void tarjetaSinFondos() {
        accounts.setBalance("tok_sin_fondos", BigDecimal.ZERO);
    }
}
