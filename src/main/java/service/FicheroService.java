package service;

import dao.MascotaDAO;
import dao.MascotaJsonDAO;
import model.Mascota;
import model.MascotaJson;
import model.Visita;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.LocalDate;

public class FicheroService {

    private final MascotaDAO mascotaDAO;
    private List<Mascota> mascotas = new ArrayList<>();

    public FicheroService(MascotaDAO mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    public static FicheroService crear() {
        return new FicheroService(new MascotaJsonDAO(Path.of("data", "mascotas.json")));
    }

    public List<Mascota> leerMascotas() {
        List<MascotaJson> mascotasJson = mascotaDAO.leerMascotas();
        mascotas = mascotasJson.stream()
                .map(MascotaJson::aEntidad)
                .toList();
        return mascotas;
    }

    public List<String> generarAgenda(LocalDate fecha) {
        List<Mascota> mascotasOrdenadas = new ArrayList<>(mascotas);
        mascotasOrdenadas.sort(Comparator.comparing(
                Mascota::getNombre,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));

        List<String> lineasAgenda = new ArrayList<>();
        lineasAgenda.add("AGENDA DEL " + fecha);
        lineasAgenda.add("================");

        int totalVisitas = 0;
        for (Mascota mascota : mascotasOrdenadas) {
            for (Visita visita : mascota.getVisitas()) {
                if (fecha.equals(visita.getFecha())) {
                    lineasAgenda.add(mascota.getNombre() + " - " + visita.getMotivo());
                    totalVisitas++;
                }
            }
        }

        lineasAgenda.add("");
        lineasAgenda.add("Total de visitas: " + totalVisitas);
        mascotaDAO.guardarAgenda(fecha, lineasAgenda);
        return lineasAgenda;
    }
}
