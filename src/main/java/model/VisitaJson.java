package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VisitaJson(
        Integer id,
        LocalDate fecha,
        String motivo,
        BigDecimal importe) {

    public Visita aEntidad() {
        return new Visita(fecha, motivo, importe);
    }
}
