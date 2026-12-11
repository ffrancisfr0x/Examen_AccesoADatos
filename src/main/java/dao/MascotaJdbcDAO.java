package dao;

import model.FacturacionMascota;
import model.Mascota;
import model.Visita;

import java.util.List;

public interface MascotaJdbcDAO {

    int importarMascotas(List<Mascota> mascotas);

    void registrarVisita(int mascotaId, Visita visita);

    List<FacturacionMascota> facturacionPorMascota();
}
