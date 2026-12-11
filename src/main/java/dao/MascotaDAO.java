package dao;

import model.Mascota;

import java.time.LocalDate;
import java.util.List;

public interface MascotaDAO {

    List<Mascota> leerMascotas();

    void guardarAgenda(LocalDate fecha, List<String> lineas);
}
