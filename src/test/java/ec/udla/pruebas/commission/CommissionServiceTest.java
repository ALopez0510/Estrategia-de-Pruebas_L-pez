package ec.udla.pruebas.commission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Casos principales: un monto representativo por tramo, monto negativo y la interaccion con el puerto. */
@ExtendWith(MockitoExtension.class)
@DisplayName("CommissionService - casos principales")
class CommissionServiceTest {

    @Mock
    private CommissionRecorder recorder;

    private CommissionService service;

    @BeforeEach
    void setUp() {
        service = new CommissionService(recorder);
    }

    @Test
    @DisplayName("Una venta de 500 en el primer tramo paga 2 % = 10,00")
    void ventaDelPrimerTramoPagaDosPorCiento() {
        // Preparar
        BigDecimal monto = new BigDecimal("500.00");
        // Ejecutar
        BigDecimal comision = service.calculate(monto);
        // Verificar
        assertThat(comision).isEqualByComparingTo("10.00");
    }

    @Test
    @DisplayName("Una venta de 2 000 en el segundo tramo paga 3,5 % = 70,00")
    void ventaDelSegundoTramoPagaTresYMedioPorCiento() {
        BigDecimal comision = service.calculate(new BigDecimal("2000.00"));

        assertThat(comision).isEqualByComparingTo("70.00");
    }

    @Test
    @DisplayName("Una venta de 7 000 en el tercer tramo paga 5 % = 350,00")
    void ventaDelTercerTramoPagaCincoPorCiento() {
        BigDecimal comision = service.calculate(new BigDecimal("7000.00"));

        assertThat(comision).isEqualByComparingTo("350.00");
    }

    @Test
    @DisplayName("Una venta de 20 000 en el ultimo tramo paga 7 % = 1 400,00")
    void ventaDelUltimoTramoPagaSietePorCiento() {
        BigDecimal comision = service.calculate(new BigDecimal("20000.00"));

        assertThat(comision).isEqualByComparingTo("1400.00");
    }

    @Test
    @DisplayName("Un monto negativo se rechaza con InvalidSaleAmountException")
    void montoNegativoSeRechaza() {
        assertThatThrownBy(() -> service.calculate(new BigDecimal("-50.00")))
                .isInstanceOf(InvalidSaleAmountException.class)
                .hasMessageContaining("negativo");
    }

    @Test
    @DisplayName("Registrar una venta guarda el registro con tasa y comision en el puerto")
    void registrarVentaGuardaElRegistro() {
        // Preparar
        ArgumentCaptor<CommissionRecord> captor = ArgumentCaptor.forClass(CommissionRecord.class);
        // Ejecutar
        CommissionRecord devuelto = service.register("V-001", new BigDecimal("2000.00"));
        // Verificar
        verify(recorder).save(captor.capture());
        CommissionRecord guardado = captor.getValue();
        assertThat(guardado).isEqualTo(devuelto);
        assertThat(guardado.sellerId()).isEqualTo("V-001");
        assertThat(guardado.rate()).isEqualByComparingTo("0.035");
        assertThat(guardado.commission()).isEqualByComparingTo("70.00");
    }

    @Test
    @DisplayName("Registrar una venta con monto negativo no llama al puerto")
    void registrarMontoNegativoNoGuardaNada() {
        assertThatThrownBy(() -> service.register("V-001", new BigDecimal("-1.00")))
                .isInstanceOf(InvalidSaleAmountException.class);

        verifyNoInteractions(recorder);
    }
}
