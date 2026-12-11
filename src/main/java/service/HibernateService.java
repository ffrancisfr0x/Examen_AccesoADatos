package service;

import config.SessionFactoryProvider;
import dao.MascotaJsonDAO;
import model.FacturacionMascota;
import model.Mascota;
import model.Visita;
import repository.MascotaRepository;
import repository.MascotaRepositoryHibernate;

import java.nio.file.Path;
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

    public int importarMascotas(Path rutaJson) {
        // 1. Leer las mascotas del JSON  2. Insertar las que no existen en una transacción.
        List<Mascota> mascotas = new MascotaJsonDAO(rutaJson).leerMascotas();
        return mascotaRepository.importarMascotas(mascotas);
    }

    public void registrarVisita(int mascotaId, Visita visita) {
        // 1. Validar los datos  2. Registrar la visita y actualizar la mascota en una transacción.
        if (mascotaId <= 0) {
            throw new IllegalArgumentException("El id de la mascota debe ser mayor que cero.");
        }
        if (visita == null || visita.getFecha() == null || visita.getImporte() == null) {
            throw new IllegalArgumentException("La visita, fecha e importe son obligatorios.");
        }
        if (!mascotaRepository.registrarVisita(mascotaId, visita)) {
            throw new IllegalStateException("No existe la mascota con id " + mascotaId);
        }
    }

    public List<FacturacionMascota> facturacionPorMascota() {
        // 1. Consultar el total facturado de cada mascota por su id.
        return mascotaRepository.facturacionPorMascota();
    }
}
