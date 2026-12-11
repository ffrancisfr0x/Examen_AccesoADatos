package main;

import model.Mascota;
import service.FicheroService;

import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        FicheroService servicio = FicheroService.crear();
        List<Mascota> mascotas = servicio.leerMascotas();
        System.out.println("Mascotas cargadas en memoria: " + mascotas.size());

        LocalDate fechaAgenda = LocalDate.of(2025, 1, 10);
        servicio.generarAgenda(fechaAgenda);
        System.out.println("Agenda guardada para " + fechaAgenda);
    }
}
