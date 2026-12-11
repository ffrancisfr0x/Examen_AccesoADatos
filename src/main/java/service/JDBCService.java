package service;

import config.DatabaseConfig;
import dao.MascotaJdbcDAO;
import dao.MascotaDAOJdbc;
import dao.MascotaJsonDAO;
import model.FacturacionMascota;
import model.Mascota;
import model.MascotaJson;
import model.Visita;

import java.nio.file.Path;
import java.util.List;

public class JDBCService {

    private final MascotaJdbcDAO mascotaDAO;

    public JDBCService(MascotaJdbcDAO mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    public static JDBCService crear() {
        return new JDBCService(new MascotaDAOJdbc(DatabaseConfig.getDataSource()));
    }

    public int importarMascotas(Path rutaJson) {
        // 1. Leer el JSON  2. Importar las mascotas en una transacción.
        List<MascotaJson> mascotasJson = new MascotaJsonDAO(rutaJson).leerMascotas();
        List<Mascota> mascotas = mascotasJson.stream()
                .map(MascotaJson::aEntidad)
                .toList();
        return mascotaDAO.importarMascotas(mascotas);
    }

    public void registrarVisita(int mascotaId, Visita visita) {
        // 1. Validar los datos  2. Guardar la visita y actualizar la mascota.
        if (mascotaId <= 0) {
            throw new IllegalArgumentException("El id de la mascota debe ser mayor que cero.");
        }
        if (visita == null || visita.getFecha() == null || visita.getImporte() == null) {
            throw new IllegalArgumentException("La visita, fecha e importe son obligatorios.");
        }
        mascotaDAO.registrarVisita(mascotaId, visita);
    }

    public List<FacturacionMascota> facturacionPorMascota() {
        // 1. Consultar el total facturado de cada mascota.
        return mascotaDAO.facturacionPorMascota();
    }
}
