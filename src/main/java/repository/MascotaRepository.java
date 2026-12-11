package repository;

import model.FacturacionMascota;
import model.Mascota;
import model.Visita;

import java.util.List;

public interface MascotaRepository {

    int importarMascotas(List<Mascota> mascotas);

    boolean registrarVisita(int mascotaId, Visita visita);

    List<FacturacionMascota> facturacionPorMascota();
}
