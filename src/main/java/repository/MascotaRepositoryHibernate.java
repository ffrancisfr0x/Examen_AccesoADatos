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
        sessionFactory.inTransaction(session -> {
            session.persist(mascota);
            for (Visita visita : mascota.getVisitas()) {
                visita.setMascota(mascota);
                session.persist(visita);
            }
        });
        return mascota;
    }

    @Override
    public Optional<Mascota> buscarFichaCompleta(int mascotaId) {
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
        List<Object[]> filas = sessionFactory.fromSession(session -> session.createSelectionQuery(
                        "select v.fecha, v.motivo, v.importe, v.mascota.nombre, v.mascota.nombreDueno "
                                + "from Visita v where v.importe > :importeMinimo "
                                + "order by v.importe desc",
                        Object[].class)
                .setParameter("importeMinimo", importeMinimo)
                .getResultList());

        return filas.stream()
                .map(fila -> new VisitaCara(
                        (java.time.LocalDate) fila[0],
                        (String) fila[1],
                        (BigDecimal) fila[2],
                        (String) fila[3],
                        (String) fila[4]))
                .toList();
    }
}
