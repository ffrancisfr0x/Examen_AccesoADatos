package main;

import model.Mascota;
import service.FicheroService;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        FicheroService servicio = FicheroService.crear();
        List<Mascota> mascotas = servicio.cargarMascotas();
        System.out.println("Mascotas cargadas en memoria: " + mascotas.size());
    }
}
