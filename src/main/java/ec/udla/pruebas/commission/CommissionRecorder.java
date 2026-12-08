package ec.udla.pruebas.commission;

/** Puerto de salida: guarda la comision calculada (BD, cola, etc.). En las pruebas se simula con Mockito. */
public interface CommissionRecorder {
    void save(CommissionRecord record);
}
