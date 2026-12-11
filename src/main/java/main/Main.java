package main;

import config.SessionFactoryProvider;
import model.FacturacionMascota;
import model.Mascota;
import model.Visita;
import service.FicheroService;
import service.HibernateService;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {
            System.out.println("==== HU1 ====");
            FicheroService ficheroService = FicheroService.crear();
            List<Mascota> mascotas = ficheroService.leerMascotas();
            System.out.println("Mascotas cargadas en memoria: " + mascotas.size());

            System.out.println("\n==== HU2 ====");
            List<String> agenda = ficheroService.generarAgenda(LocalDate.of(2025, 1, 10));
            imprimirAgenda(agenda);
            agenda = ficheroService.generarAgenda(LocalDate.of(2026, 4, 12));
            imprimirAgenda(agenda);

            HibernateService servicio = HibernateService.crear();

            System.out.println("\n==== HU3 ====");
            int primeraImportacion = servicio.importarMascotas(Path.of("data", "mascotas.json"));
            int segundaImportacion = servicio.importarMascotas(Path.of("data", "mascotas.json"));
            System.out.println("Mascotas insertadas: " + primeraImportacion);
            System.out.println("Mascotas insertadas en la segunda importación: " + segundaImportacion);

            if (args.length == 5 && args[0].equals("registrarVisita")) {
                System.out.println("\n==== HU4 ====");
                int mascotaId = Integer.parseInt(args[1]);
                LocalDate fecha = LocalDate.parse(args[2]);
                String motivo = args[3];
                BigDecimal importe = new BigDecimal(args[4]);
                servicio.registrarVisita(mascotaId, new Visita(fecha, motivo, importe));
                System.out.println("Visita registrada correctamente.");
            }

            System.out.println("\n==== HU5 ====");
            for (FacturacionMascota facturacion : servicio.facturacionPorMascota()) {
                System.out.println(facturacion.getMascotaId() + " - "
                        + facturacion.getNombreMascota() + " - "
                        + facturacion.getImporteTotal());
            }
        } finally {
            SessionFactoryProvider.cerrar();
        }
    }

    private static void imprimirAgenda(List<String> agenda) {
        for (String linea : agenda) {
            System.out.println(linea);
        }
    }
}
