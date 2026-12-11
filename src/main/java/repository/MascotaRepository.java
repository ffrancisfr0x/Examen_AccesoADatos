package repository;

import model.Mascota;
import model.VisitaCara;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MascotaRepository {

    Mascota guardarMascotaConVisitas(Mascota mascota);

    Optional<Mascota> buscarFichaCompleta(int mascotaId);

    boolean moverVisita(int visitaId, int mascotaDestinoId);

    List<VisitaCara> visitasCaras(BigDecimal importeMinimo);
}
