package config;

import dao.PersistenciaException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class SessionFactoryProvider {

    private static SessionFactory sessionFactory;

    private SessionFactoryProvider() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            Properties propiedades = leerPropiedades();
            Configuration configuracion = new Configuration().configure();
            configuracion.setProperty("hibernate.connection.url", propiedades.getProperty("db.url"));
            configuracion.setProperty("hibernate.connection.username", propiedades.getProperty("db.user"));
            configuracion.setProperty("hibernate.connection.password", propiedades.getProperty("db.password"));

            try {
                sessionFactory = configuracion.buildSessionFactory();
            } catch (RuntimeException e) {
                throw new PersistenciaException(
                        "No se pudo conectar con " + propiedades.getProperty("db.url")
                                + ". Comprueba que MySQL está arrancado (docker compose up -d).",
                        e);
            }
        }
        return sessionFactory;
    }

    private static Properties leerPropiedades() {
        Properties propiedades = new Properties();
        try (InputStream entrada = SessionFactoryProvider.class.getResourceAsStream("/db.properties")) {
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
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}
