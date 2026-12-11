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
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                ejecutarTodasEnOrden();
            } else if (args[0].matches("HU[6-9]")) {
                switch (args[0]) {
                    case "HU6" -> {
                        if (args.length < 6 || (args.length - 6) % 3 != 0) {
                            throw new IllegalArgumentException(
                                    "Uso: HU6 <nombre> <especie> <fechaNacimiento|-> <nombreDueno> "
                                            + "<telefonoDueno|-> [<fechaVisita> <motivo> <importe>]...");
                        }

                        List<Visita> visitas = new ArrayList<>();
                        for (int i = 6; i < args.length; i += 3) {
                            visitas.add(new Visita(
                                    LocalDate.parse(args[i]),
                                    args[i + 1],
                                    new BigDecimal(args[i + 2])));
                        }

                        LocalDate fechaNacimiento = args[3].equals("-")
                                ? null
                                : LocalDate.parse(args[3]);
                        String telefonoDueno = args[5].equals("-") ? null : args[5];
                        Mascota mascota = HibernateService.crear().guardarMascotaConVisitas(
                                args[1], args[2], fechaNacimiento, args[4], telefonoDueno, visitas);

                        System.out.println("==== HU6 ====");
                        System.out.println("Mascota guardada con id " + mascota.getId());
                        for (Visita visita : mascota.getVisitas()) {
                            System.out.println("Visita guardada con id " + visita.getId());
                        }
                    }
                    case "HU7" -> {
                        if (args.length != 2) {
                            throw new IllegalArgumentException("Uso: HU7 <idMascota>");
                        }
                        Mascota mascota = HibernateService.crear()
                                .buscarFichaCompleta(Integer.parseInt(args[1]));
                        System.out.println("==== HU7 ====");
                        System.out.println("Mascota: " + mascota.getNombre());
                        System.out.println("Especie: " + mascota.getEspecie());
                        System.out.println("Fecha de nacimiento: " + mascota.getFechaNacimiento());
                        System.out.println("Dueño: " + mascota.getNombreDueno());
                        System.out.println("Teléfono del dueño: " + mascota.getTelefonoDueno());
                        System.out.println("Última visita: " + mascota.getUltimaVisita());
                        for (Visita visita : mascota.getVisitas()) {
                            System.out.println(visita.getFecha() + " - "
                                    + visita.getMotivo() + " - " + visita.getImporte());
                        }
                    }
                    case "HU8" -> {
                        if (args.length != 3) {
                            throw new IllegalArgumentException("Uso: HU8 <idVisita> <idMascotaDestino>");
                        }
                        HibernateService.crear().moverVisita(
                                Integer.parseInt(args[1]), Integer.parseInt(args[2]));
                        System.out.println("==== HU8 ====");
                        System.out.println("Visita movida correctamente.");
                    }
                    case "HU9" -> {
                        if (args.length != 2) {
                            throw new IllegalArgumentException("Uso: HU9 <importeMinimo>");
                        }
                        List<VisitaCara> visitas = HibernateService.crear()
                                .visitasCaras(new BigDecimal(args[1]));
                        System.out.println("==== HU9 ====");
                        for (VisitaCara visita : visitas) {
                            System.out.println(visita.fecha() + " - " + visita.motivo() + " - "
                                    + visita.importe() + " - " + visita.nombreMascota()
                                    + " - " + visita.nombreDueno());
                        }
                    }
                    default -> throw new IllegalArgumentException(
                            "Historia Hibernate no válida: " + args[0]);
                }
            } else {
                validarArgumentos(args);
                ejecutarHistoriasFicherosYJDBC(args);
            }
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
        System.out.println("==== HU1 ====");
        FicheroService ficheroService = FicheroService.crear();
        System.out.println("Mascotas cargadas en memoria: " + ficheroService.leerMascotas().size());

        System.out.println("\n==== HU2 ====");
        imprimirAgenda(ficheroService.generarAgenda(LocalDate.of(2026, 4, 12)));

        JDBCService jdbcService = JDBCService.crear();

        System.out.println("\n==== HU3 ====");
        Path json = Path.of("data", "mascotas.json");
        System.out.println("Mascotas insertadas: " + jdbcService.importarMascotas(json));
        System.out.println("Mascotas insertadas al repetir la importación: "
                + jdbcService.importarMascotas(json));

        System.out.println("\n==== HU4 ====");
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

        System.out.println("\n==== HU5 ====");
        for (FacturacionMascota facturacion : jdbcService.facturacionPorMascota()) {
            System.out.println(facturacion.getMascotaId() + " - " + facturacion.getNombreMascota()
                    + " - " + facturacion.getImporteTotal());
        }

        HibernateService hibernateService = HibernateService.crear();

        System.out.println("\n==== HU6 ====");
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

        System.out.println("\n==== HU7 ====");
        imprimirFicha(hibernateService.buscarFichaCompleta(toby.getId()));
        imprimirFicha(hibernateService.buscarFichaCompleta(kira.getId()));
        try {
            hibernateService.buscarFichaCompleta(999);
        } catch (IllegalStateException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }

        System.out.println("\n==== HU8 ====");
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

        System.out.println("\n==== HU9 ====");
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

    private static void validarArgumentos(String[] args) {
        if (args.length == 0) {
            return;
        }
        if (!args[0].equals("registrarVisita") || args.length != 5) {
            throw new IllegalArgumentException(
                    "Uso: Main [registrarVisita <idMascota> <fecha> <motivo> <importe>]");
        }
    }

    private static void ejecutarHistoriasFicherosYJDBC(String[] args) {
        System.out.println("==== HU1 ====");
        FicheroService ficheroService = FicheroService.crear();
        List<Mascota> mascotas = ficheroService.leerMascotas();
        System.out.println("Mascotas cargadas en memoria: " + mascotas.size());

        System.out.println("\n==== HU2 ====");
        List<String> agenda = ficheroService.generarAgenda(LocalDate.of(2025, 1, 10));
        imprimirAgenda(agenda);
        agenda = ficheroService.generarAgenda(LocalDate.of(2026, 4, 12));
        imprimirAgenda(agenda);

        JDBCService servicio = JDBCService.crear();

        System.out.println("\n==== HU3 ====");
        int primeraImportacion = servicio.importarMascotas(Path.of("data", "mascotas.json"));
        int segundaImportacion = servicio.importarMascotas(Path.of("data", "mascotas.json"));
        System.out.println("Mascotas insertadas: " + primeraImportacion);
        System.out.println("Mascotas insertadas en la segunda importación: " + segundaImportacion);

        if (args.length > 0) {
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
    }

    private static void imprimirAgenda(List<String> agenda) {
        for (String linea : agenda) {
            System.out.println(linea);
        }
    }

}
