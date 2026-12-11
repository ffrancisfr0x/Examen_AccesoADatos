package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public record MascotaJson(
        Integer id,
        String nombre,
        String especie,
        LocalDate fechaNacimiento,
        String nombreDueno,
        String telefonoDueno,
        LocalDate ultimaVisita,
        List<VisitaJson> visitas) {

    public Mascota aEntidad() {
        List<Visita> visitasEntidad = new ArrayList<>();
        if (visitas != null) {
            for (VisitaJson visitaJson : visitas) {
                visitasEntidad.add(visitaJson.aEntidad());
            }
        }

        Mascota mascota = new Mascota(
                nombre,
                especie,
                fechaNacimiento,
                nombreDueno,
                telefonoDueno,
                visitasEntidad);
        mascota.setUltimaVisita(ultimaVisita);

        for (Visita visita : visitasEntidad) {
            visita.setMascota(mascota);
        }

        return mascota;
    }
}
