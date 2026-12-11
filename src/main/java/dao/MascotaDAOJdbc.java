package dao;

import model.FacturacionMascota;
import model.Mascota;
import model.Visita;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOJdbc implements MascotaJdbcDAO {

    private final DataSource dataSource;

    public MascotaDAOJdbc(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public int importarMascotas(List<Mascota> mascotas) {
        String sqlExiste = "SELECT id FROM mascota WHERE nombre = ? AND nombre_dueno = ?";
        String sqlInsertar = """
                INSERT INTO mascota
                    (nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = dataSource.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                int insertadas = 0;
                for (Mascota mascota : mascotas) {
                    if (!existeMascota(conexion, sqlExiste, mascota)) {
                        insertarMascota(conexion, sqlInsertar, mascota);
                        insertadas++;
                    }
                }
                conexion.commit();
                return insertadas;
            } catch (SQLException | RuntimeException e) {
                rollback(conexion, e);
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron importar las mascotas.", e);
        }
    }

    private boolean existeMascota(Connection conexion, String sql, Mascota mascota) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, mascota.getNombre());
            sentencia.setString(2, mascota.getNombreDueno());
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private void insertarMascota(Connection conexion, String sql, Mascota mascota) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, mascota.getNombre());
            sentencia.setString(2, mascota.getEspecie());
            ponerFecha(sentencia, 3, mascota.getFechaNacimiento());
            sentencia.setString(4, mascota.getNombreDueno());
            sentencia.setString(5, mascota.getTelefonoDueno());
            ponerFecha(sentencia, 6, mascota.getUltimaVisita());
            sentencia.executeUpdate();
        }
    }

    @Override
    public void registrarVisita(int mascotaId, Visita visita) {
        String sqlVisita = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";
        String sqlMascota = "UPDATE mascota SET ultima_visita = ? WHERE id = ?";

        try (Connection conexion = dataSource.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlMascota)) {
                    sentencia.setDate(1, Date.valueOf(visita.getFecha()));
                    sentencia.setInt(2, mascotaId);
                    if (sentencia.executeUpdate() == 0) {
                        throw new IllegalStateException("No existe la mascota con id " + mascotaId);
                    }
                }

                try (PreparedStatement sentencia = conexion.prepareStatement(sqlVisita)) {
                    sentencia.setDate(1, Date.valueOf(visita.getFecha()));
                    sentencia.setString(2, visita.getMotivo());
                    sentencia.setBigDecimal(3, visita.getImporte());
                    sentencia.setInt(4, mascotaId);
                    sentencia.executeUpdate();
                }

                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(conexion, e);
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la visita.", e);
        }
    }

    @Override
    public List<FacturacionMascota> facturacionPorMascota() {
        String sql = """
                SELECT m.id, m.nombre, COALESCE(SUM(v.importe), 0.00) AS importe_total
                FROM mascota m
                LEFT JOIN visita v ON v.mascota_id = m.id
                GROUP BY m.id, m.nombre
                ORDER BY m.id
                """;

        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            List<FacturacionMascota> facturacion = new ArrayList<>();
            while (resultado.next()) {
                BigDecimal importeTotal = resultado.getBigDecimal("importe_total");
                facturacion.add(new FacturacionMascota(
                        resultado.getInt("id"),
                        resultado.getString("nombre"),
                        importeTotal));
            }
            return facturacion;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar la facturación por mascota.", e);
        }
    }

    private void ponerFecha(PreparedStatement sentencia, int indice, java.time.LocalDate fecha)
            throws SQLException {
        if (fecha == null) {
            sentencia.setNull(indice, Types.DATE);
        } else {
            sentencia.setDate(indice, Date.valueOf(fecha));
        }
    }

    private void rollback(Connection conexion, Exception error) {
        try {
            conexion.rollback();
        } catch (SQLException errorRollback) {
            error.addSuppressed(errorRollback);
        }
    }
}
