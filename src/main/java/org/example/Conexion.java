package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "root";

    public static SessionFactory crearFactory(String baseDatos, Class<?>... entidades) {
        Configuration configuracion = new Configuration()
                .setProperty("hibernate.connection.url", URL + baseDatos)
                .setProperty("hibernate.connection.username", USUARIO)
                .setProperty("hibernate.connection.password", PASSWORD);
        for (Class<?> entidad : entidades) {
            configuracion.addAnnotatedClass(entidad);
        }
        return configuracion.buildSessionFactory();
    }
}
