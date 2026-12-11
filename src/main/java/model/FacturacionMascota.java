package model;

import java.math.BigDecimal;

public class FacturacionMascota {

    private final Integer mascotaId;
    private final String nombreMascota;
    private final BigDecimal importeTotal;

    public FacturacionMascota(Integer mascotaId, String nombreMascota, BigDecimal importeTotal) {
        this.mascotaId = mascotaId;
        this.nombreMascota = nombreMascota;
        this.importeTotal = importeTotal;
    }

    public Integer getMascotaId() {
        return mascotaId;
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public BigDecimal getImporteTotal() {
        return importeTotal;
    }
}
