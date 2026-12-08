package ec.udla.pruebas.commission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Limites de cada tramo (uno antes, en el limite y uno despues), redondeo HALF_UP y entradas invalidas.
 * Estas pruebas se agregaron despues del primer informe de PIT para matar los mutantes que sobrevivieron.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CommissionService - limites, redondeo y errores")
class CommissionServiceBoundaryTest {

    @Mock
    private CommissionRecorder recorder;

    private CommissionService service;

    @BeforeEach
    void setUp() {
        service = new CommissionService(recorder);
    }

    @ParameterizedTest(name = "monto {0} -> tasa {1}, comision {2}")
    @DisplayName("Cada borde de tramo aplica la tasa correcta")
    @CsvSource({
            // monto,   tasa,  comision
            "0.00,      0.020, 0.00",
            "0.01,      0.020, 0.00",
            "999.99,    0.020, 20.00",
            "1000.00,   0.035, 35.00",
            "1000.01,   0.035, 35.00",
            "4999.99,   0.035, 175.00",
            "5000.00,   0.050, 250.00",
            "5000.01,   0.050, 250.00",
            "9999.99,   0.050, 500.00",
            "10000.00,  0.070, 700.00",
            "10000.01,  0.070, 700.00"
    })
    void bordeDeTramoAplicaTasaCorrecta(String monto, String tasaEsperada, String comisionEsperada) {
        // Preparar
        BigDecimal venta = new BigDecimal(monto);
        // Ejecutar
        BigDecimal tasa = service.rateFor(venta);
        BigDecimal comision = service.calculate(venta);
        // Verificar
        assertThat(tasa).isEqualByComparingTo(tasaEsperada);
        assertThat(comision).isEqualByComparingTo(comisionEsperada);
        assertThat(comision.scale()).isEqualTo(2);
    }

    @ParameterizedTest(name = "monto {0} -> comision {1}")
    @DisplayName("El redondeo es HALF_UP a dos decimales")
    @CsvSource({
            "0.25,     0.01",   // 0,005   -> 0,01 (HALF_EVEN daria 0,00)
            "0.24,     0.00",   // 0,0048  -> 0,00
            "333.33,   6.67",   // 6,6666  -> 6,67
            "1234.57,  43.21",  // 43,20995 -> 43,21
            "5555.55,  277.78", // 277,7775 -> 277,78
            "12345.67, 864.20"  // 864,1969 -> 864,20
    })
    void redondeoHalfUpADosDecimales(String monto, String esperado) {
        BigDecimal comision = service.calculate(new BigDecimal(monto));

        assertThat(comision).isEqualByComparingTo(esperado);
        assertThat(comision.scale()).isEqualTo(2);
    }

    @ParameterizedTest(name = "monto {0} se rechaza")
    @DisplayName("Cualquier monto negativo se rechaza, incluso -0,01")
    @ValueSource(strings = {"-0.01", "-1000.00", "-99999.99"})
    void montoNegativoSeRechaza(String monto) {
        assertThatThrownBy(() -> service.calculate(new BigDecimal(monto)))
                .isInstanceOf(InvalidSaleAmountException.class)
                .hasMessageContaining(monto);
    }

    @Test
    @DisplayName("Un monto nulo se rechaza con mensaje claro")
    void montoNuloSeRechaza() {
        assertThatThrownBy(() -> service.calculate(null))
                .isInstanceOf(InvalidSaleAmountException.class)
                .hasMessage("El monto de la venta es obligatorio");
    }

    @ParameterizedTest(name = "vendedor \"{0}\" se rechaza")
    @DisplayName("Registrar sin vendedor se rechaza y no llama al puerto")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void registrarSinVendedorSeRechaza(String vendedor) {
        assertThatThrownBy(() -> service.register(vendedor, new BigDecimal("100.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El vendedor es obligatorio");

        verifyNoInteractions(recorder);
    }

    @Test
    @DisplayName("Registrar redondea igual que calcular (0,25 -> 0,01)")
    void registrarRedondeaIgualQueCalcular() {
        CommissionRecord record = service.register("V-002", new BigDecimal("0.25"));

        assertThat(record.commission()).isEqualByComparingTo("0.01");
        assertThat(record.saleAmount()).isEqualByComparingTo("0.25");
    }

    @Test
    @DisplayName("El servicio exige un puerto de registro")
    void constructorExigePuerto() {
        assertThatThrownBy(() -> new CommissionService(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Un tramo sin tope contiene montos muy grandes")
    void tramoSinTopeContieneMontosGrandes() {
        CommissionTier ultimo = CommissionService.TIERS.get(3);

        assertThat(ultimo.contains(new BigDecimal("999999999.99"))).isTrue();
        assertThat(ultimo.contains(new BigDecimal("9999.99"))).isFalse();
    }
}
