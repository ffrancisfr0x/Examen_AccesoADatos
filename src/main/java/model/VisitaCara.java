package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VisitaCara(
        LocalDate fecha,
        String motivo,
        BigDecimal importe,
        String nombreMascota,
        String nombreDueno) {
}
