package main;

import config.DatabaseConfig;
import config.SessionFactoryProvider;
import model.FacturacionMascota;
import model.Mascota;
import model.Visita;
import model.VisitaCara;
import service.FicheroService;
import service.HibernateService;
import service.JDBCService;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {
            ejecutarTodasEnOrden();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Error de datos: " + e.getMessage());
        } finally {
            SessionFactoryProvider.cerrar();
            DatabaseConfig.cerrar();
        }
    }

    private static void ejecutarTodasEnOrden() {
        System.out.println("==== H1 ====");
        FicheroService ficheroService = FicheroService.crear();
        System.out.println("Mascotas cargadas en memoria: " + ficheroService.leerMascotas().size());

        System.out.println("\n==== H2 ====");
        imprimirAgenda(ficheroService.generarAgenda(LocalDate.of(2026, 4, 12)));

        JDBCService jdbcService = JDBCService.crear();

        System.out.println("\n==== H3 ====");
        Path json = Path.of("data", "mascotas.json");
        System.out.println("Mascotas insertadas: " + jdbcService.importarMascotas(json));
        System.out.println("Mascotas insertadas al repetir la importación: "
                + jdbcService.importarMascotas(json));

        System.out.println("\n==== H4 ====");
        jdbcService.registrarVisita(1, new Visita(
                LocalDate.of(2026, 12, 11),
                "Revisión anual",
                new BigDecimal("50.00")));
        System.out.println("Visita registrada a la mascota 1");
        try {
            jdbcService.registrarVisita(999, new Visita(
                    LocalDate.of(2026, 12, 11),
                    "Revisión",
                    new BigDecimal("30.00")));
        } catch (IllegalStateException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }

        System.out.println("\n==== H5 ====");
        for (FacturacionMascota facturacion : jdbcService.facturacionPorMascota()) {
            System.out.println(facturacion.getMascotaId() + " - " + facturacion.getNombreMascota()
                    + " - " + facturacion.getImporteTotal());
        }

        HibernateService hibernateService = HibernateService.crear();

        System.out.println("\n==== H6 ====");
        Mascota toby = hibernateService.guardarMascotaConVisitas(
                "Toby",
                "Perro",
                LocalDate.of(2023, 5, 1),
                "Laura Gil",
                "600123456",
                List.of(
                        new Visita(LocalDate.of(2026, 10, 3), "Vacunación", new BigDecimal("45.00")),
                        new Visita(LocalDate.of(2026, 11, 20), "Cirugía menor", new BigDecimal("180.00"))));
        Mascota kira = hibernateService.guardarMascotaConVisitas(
                "Kira",
                "Gato",
                null,
                "Pablo Ruiz",
                null,
                List.of());
        System.out.println("Mascota " + toby.getNombre() + " guardada con id " + toby.getId()
                + " y " + toby.getVisitas().size() + " visitas");
        System.out.println("Mascota " + kira.getNombre() + " guardada con id " + kira.getId()
                + " y " + kira.getVisitas().size() + " visitas");

        System.out.println("\n==== H7 ====");
        imprimirFicha(hibernateService.buscarFichaCompleta(toby.getId()));
        imprimirFicha(hibernateService.buscarFichaCompleta(kira.getId()));
        try {
            hibernateService.buscarFichaCompleta(999);
        } catch (IllegalStateException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }

        System.out.println("\n==== H8 ====");
        int idCirugia = toby.getVisitas().get(1).getId();
        hibernateService.moverVisita(idCirugia, kira.getId());
        System.out.println("Visita " + idCirugia + " movida de "
                + toby.getNombre() + " a " + kira.getNombre());
        imprimirFicha(hibernateService.buscarFichaCompleta(toby.getId()));
        imprimirFicha(hibernateService.buscarFichaCompleta(kira.getId()));
        try {
            hibernateService.moverVisita(999, kira.getId());
        } catch (IllegalStateException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }

        System.out.println("\n==== H9 ====");
        for (VisitaCara visita : hibernateService.visitasCaras(new BigDecimal("40"))) {
            System.out.println(visita.fecha() + " - " + visita.motivo() + " - " + visita.importe()
                    + " - " + visita.nombreMascota() + " - " + visita.nombreDueno());
        }
    }

    private static void imprimirFicha(Mascota mascota) {
        System.out.println("Mascota: " + mascota.getNombre() + " (" + mascota.getEspecie()
                + ") - dueño: " + mascota.getNombreDueno()
                + " - visitas: " + mascota.getVisitas().size());
        for (Visita visita : mascota.getVisitas()) {
            System.out.println("  " + visita.getFecha() + " - " + visita.getMotivo()
                    + " - " + visita.getImporte());
        }
    }

    private static void imprimirAgenda(List<String> agenda) {
        for (String linea : agenda) {
            System.out.println(linea);
        }
    }

}
