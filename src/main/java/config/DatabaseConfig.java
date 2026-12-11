package config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import dao.PersistenciaException;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {

    private static HikariDataSource dataSource;

    private DatabaseConfig() {
    }

    public static synchronized DataSource getDataSource() {
        if (dataSource == null) {
            Properties propiedades = leerPropiedades();
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(propiedades.getProperty("db.url"));
            config.setUsername(propiedades.getProperty("db.user"));
            config.setPassword(propiedades.getProperty("db.password"));

            try {
                dataSource = new HikariDataSource(config);
            } catch (RuntimeException e) {
                throw new PersistenciaException(
                        "No se pudo conectar con " + propiedades.getProperty("db.url")
                                + ". Comprueba que MySQL está arrancado (docker compose up -d).",
                        e);
            }
        }
        return dataSource;
    }

    private static Properties leerPropiedades() {
        Properties propiedades = new Properties();

        try (InputStream entrada = DatabaseConfig.class.getResourceAsStream("/db.properties")) {
            if (entrada == null) {
                throw new PersistenciaException(
                        "Falta src/main/resources/db.properties. Cópialo desde db.properties.example.");
            }
            propiedades.load(entrada);
            return propiedades;
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer db.properties.", e);
        }
    }

    public static synchronized void cerrar() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }
}
