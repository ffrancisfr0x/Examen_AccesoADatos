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
        List<String> agenda = servicio.generarAgenda(fechaAgenda);
        for (String linea : agenda) {
            System.out.println(linea);
        }

        // Para 2026-04-12

        LocalDate fechaAgenda2 = LocalDate.of(2026, 4, 12);
        agenda = servicio.generarAgenda(fechaAgenda2);
        for (String linea : agenda) {
            System.out.println(linea);
        }
    }
}
