package repository;

import model.FacturacionMascota;
import model.Mascota;
import model.Visita;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MascotaRepositoryHibernate implements MascotaRepository {

    private final SessionFactory sessionFactory;

    public MascotaRepositoryHibernate(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public int importarMascotas(List<Mascota> mascotas) {
        return sessionFactory.fromTransaction(session -> {
            int insertadas = 0;

            for (Mascota mascota : mascotas) {
                Long existentes = session.createSelectionQuery(
                                "select count(m) from Mascota m "
                                        + "where m.nombre = :nombre and m.nombreDueno = :nombreDueno",
                                Long.class)
                        .setParameter("nombre", mascota.getNombre())
                        .setParameter("nombreDueno", mascota.getNombreDueno())
                        .getSingleResult();

                if (existentes == 0) {
                    Mascota nueva = new Mascota(
                            mascota.getNombre(),
                            mascota.getEspecie(),
                            mascota.getFechaNacimiento(),
                            mascota.getNombreDueno(),
                            mascota.getTelefonoDueno(),
                            new ArrayList<>());
                    nueva.setUltimaVisita(mascota.getUltimaVisita());
                    session.persist(nueva);
                    insertadas++;
                }
            }

            return insertadas;
        });
    }

    @Override
    public boolean registrarVisita(int mascotaId, Visita visita) {
        return sessionFactory.fromTransaction(session -> {
            Mascota mascota = session.find(Mascota.class, mascotaId);
            if (mascota == null) {
                return false;
            }

            Visita nueva = new Visita(visita.getFecha(), visita.getMotivo(), visita.getImporte());
            nueva.setMascota(mascota);
            mascota.setUltimaVisita(visita.getFecha());
            session.persist(nueva);
            return true;
        });
    }

    @Override
    public List<FacturacionMascota> facturacionPorMascota() {
        List<Object[]> filas = sessionFactory.fromSession(session ->
                session.createSelectionQuery(
                                "select m.id, m.nombre, coalesce(sum(v.importe), 0) "
                                        + "from Mascota m left join m.visitas v "
                                        + "group by m.id, m.nombre order by m.id",
                                Object[].class)
                        .getResultList());

        List<FacturacionMascota> facturacion = new ArrayList<>();
        for (Object[] fila : filas) {
            facturacion.add(new FacturacionMascota(
                    (Integer) fila[0],
                    (String) fila[1],
                    (BigDecimal) fila[2]));
        }
        return facturacion;
    }
}
