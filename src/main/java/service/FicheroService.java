package service;

import dao.MascotaDAO;
import dao.MascotaJsonDAO;
import model.Mascota;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FicheroService {

    private final MascotaDAO mascotaDAO;
    private List<Mascota> mascotas = new ArrayList<>();

    public FicheroService(MascotaDAO mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    public static FicheroService crear() {
        return new FicheroService(new MascotaJsonDAO(Path.of("data", "mascotas.json")));
    }

    public List<Mascota> cargarMascotas() {
        mascotas = mascotaDAO.cargarMascotas();
        return mascotas;
    }
}
