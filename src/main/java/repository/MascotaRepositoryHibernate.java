package repository;

import model.Mascota;
import model.Visita;
import model.VisitaCara;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class MascotaRepositoryHibernate implements MascotaRepository {

    private final SessionFactory sessionFactory;

    public MascotaRepositoryHibernate(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Mascota guardarMascotaConVisitas(Mascota mascota) {
        sessionFactory.inTransaction(session -> session.persist(mascota));
        return mascota;
    }

    @Override
    public Optional<Mascota> buscarFichaCompleta(int mascotaId) {
        // Las visitas se usan fuera de esta sesión; left join también incluye mascotas sin visitas.
        return sessionFactory.fromSession(session -> session.createSelectionQuery(
                        "select distinct m from Mascota m left join fetch m.visitas where m.id = :id",
                        Mascota.class)
                .setParameter("id", mascotaId)
                .uniqueResultOptional());
    }

    @Override
    public boolean moverVisita(int visitaId, int mascotaDestinoId) {
        return sessionFactory.fromTransaction(session -> {
            Visita visita = session.find(Visita.class, visitaId);
            Mascota mascotaDestino = session.find(Mascota.class, mascotaDestinoId);

            if (visita == null || mascotaDestino == null) {
                return false;
            }

            visita.setMascota(mascotaDestino);
            return true;
        });
    }

    @Override
    public List<VisitaCara> visitasCaras(BigDecimal importeMinimo) {
        return sessionFactory.fromSession(session -> session.createSelectionQuery(
                        "select new model.VisitaCara(v.fecha, v.motivo, v.importe, m.nombre, m.nombreDueno) "
                                + "from Visita v join v.mascota m "
                                + "where v.importe > :importeMinimo "
                                + "order by v.importe desc",
                        VisitaCara.class)
                .setParameter("importeMinimo", importeMinimo)
                .getResultList());
    }
}
