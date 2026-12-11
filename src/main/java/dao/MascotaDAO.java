package dao;

import model.MascotaJson;

import java.time.LocalDate;
import java.util.List;

public interface MascotaDAO {

    List<MascotaJson> leerMascotas();

    void guardarAgenda(LocalDate fecha, List<String> lineas);
}
