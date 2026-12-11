package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Visita {

    private LocalDate fecha;
    private String motivo;
    private BigDecimal importe;

    public Visita() {
    }

    public Visita(LocalDate fecha, String motivo, BigDecimal importe) {
        this.fecha = fecha;
        this.motivo = motivo;
        this.importe = importe;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }
}
