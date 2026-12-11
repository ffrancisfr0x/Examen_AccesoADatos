package main;

import config.DatabaseConfig;
import model.FacturacionMascota;
import model.Visita;
import service.JDBCService;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {
        try {
            JDBCService servicio = JDBCService.crear();
            if (args.length == 5 && args[0].equals("registrarVisita")) {
                int mascotaId = Integer.parseInt(args[1]);
                LocalDate fecha = LocalDate.parse(args[2]);
                String motivo = args[3];
                BigDecimal importe = new BigDecimal(args[4]);
                servicio.registrarVisita(mascotaId, new Visita(fecha, motivo, importe));
                System.out.println("Visita registrada correctamente.");
                return;
            }

            int primeraImportacion = servicio.importarMascotas(Path.of("data", "mascotas.json"));
            int segundaImportacion = servicio.importarMascotas(Path.of("data", "mascotas.json"));
            System.out.println("Mascotas insertadas: " + primeraImportacion);
            System.out.println("Mascotas insertadas en la segunda importación: " + segundaImportacion);

            for (FacturacionMascota facturacion : servicio.facturacionPorMascota()) {
                System.out.println(facturacion.getMascotaId() + " - "
                        + facturacion.getNombreMascota() + " - "
                        + facturacion.getImporteTotal());
            }
        } finally {
            DatabaseConfig.cerrar();
        }
    }
}
