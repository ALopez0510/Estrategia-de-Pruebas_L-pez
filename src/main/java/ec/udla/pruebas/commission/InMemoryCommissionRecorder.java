package ec.udla.pruebas.commission;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;

/** Implementacion simple para que la aplicacion arranque; las pruebas unitarias usan un mock. */
@Component
public class InMemoryCommissionRecorder implements CommissionRecorder {
    private final List<CommissionRecord> records = new CopyOnWriteArrayList<>();

    @Override
    public void save(CommissionRecord record) {
        records.add(record);
    }

    public List<CommissionRecord> findAll() {
        return List.copyOf(records);
    }
}
