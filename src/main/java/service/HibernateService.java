package service;

import config.SessionFactoryProvider;
import model.Mascota;
import model.Visita;
import model.VisitaCara;
import repository.MascotaRepository;
import repository.MascotaRepositoryHibernate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HibernateService {

    private final MascotaRepository mascotaRepository;

    public HibernateService(MascotaRepository mascotaRepository) {
        this.mascotaRepository = mascotaRepository;
    }

    public static HibernateService crear() {
        return new HibernateService(
                new MascotaRepositoryHibernate(SessionFactoryProvider.getSessionFactory()));
    }

    public Mascota guardarMascotaConVisitas(
            String nombre,
            String especie,
            LocalDate fechaNacimiento,
            String nombreDueno,
            String telefonoDueno,
            List<Visita> visitas) {
        // 1. Validar los datos  2. Crear la mascota  3. Guardar mascota y visitas en una transacción.
        List<String> errores = new ArrayList<>();
        if (nombre == null || nombre.isBlank()) errores.add("el nombre es obligatorio");
        if (especie == null || especie.isBlank()) errores.add("la especie es obligatoria");
        if (nombreDueno == null || nombreDueno.isBlank()) errores.add("el nombre del dueño es obligatorio");
        if (visitas == null) errores.add("la lista de visitas es obligatoria");

        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }

        for (Visita visita : visitas) {
            if (visita == null || visita.getFecha() == null || visita.getImporte() == null) {
                throw new IllegalArgumentException("Cada visita necesita fecha e importe.");
            }
        }

        Mascota mascota = new Mascota(
                nombre.trim(),
                especie.trim(),
                fechaNacimiento,
                nombreDueno.trim(),
                telefonoDueno,
                visitas);
        return mascotaRepository.guardarMascotaConVisitas(mascota);
    }

    public Mascota buscarFichaCompleta(int mascotaId) {
        // 1. Validar el id  2. Buscar la mascota con todas sus visitas.
        if (mascotaId <= 0) {
            throw new IllegalArgumentException("El id de la mascota debe ser mayor que cero.");
        }
        return mascotaRepository.buscarFichaCompleta(mascotaId)
                .orElseThrow(() -> new IllegalStateException("No existe la mascota con id " + mascotaId));
    }

    public void moverVisita(int visitaId, int mascotaDestinoId) {
        // 1. Validar los ids  2. Cambiar la mascota de la visita dentro de una transacción.
        if (visitaId <= 0 || mascotaDestinoId <= 0) {
            throw new IllegalArgumentException("Los ids deben ser mayores que cero.");
        }
        if (!mascotaRepository.moverVisita(visitaId, mascotaDestinoId)) {
            throw new IllegalStateException("No existe la visita o la mascota de destino.");
        }
    }

    public List<VisitaCara> visitasCaras(BigDecimal importeMinimo) {
        // 1. Validar el importe  2. Consultar las visitas que lo superan, ordenadas por importe.
        if (importeMinimo == null || importeMinimo.signum() < 0) {
            throw new IllegalArgumentException("El importe mínimo debe ser cero o mayor.");
        }
        return mascotaRepository.visitasCaras(importeMinimo);
    }
}
