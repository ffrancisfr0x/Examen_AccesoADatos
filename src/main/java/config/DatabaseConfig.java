package config;

import com.mysql.cj.jdbc.MysqlDataSource;
import dao.PersistenciaException;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {

    private static MysqlDataSource dataSource;

    private DatabaseConfig() {
    }

    public static synchronized DataSource getDataSource() {
        if (dataSource == null) {
            Properties propiedades = leerPropiedades();
            dataSource = new MysqlDataSource();
            dataSource.setURL(propiedades.getProperty("db.url"));
            dataSource.setUser(propiedades.getProperty("db.user"));
            dataSource.setPassword(propiedades.getProperty("db.password"));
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
        dataSource = null;
    }
}
