
package com.vetCare.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private static final String URL = "jdbc:mysql://localhost:3306/vetcare";
    private static final String USUARIO = "root";
    private static final String CLAVE = "r1a4q1u7el";//cadena conexion con base de datos

    static {
        try {
            // Tomcat necesita que el driver se cargue a mano una vez.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("No se encontró el driver de MySQL", e);
        }
    }
//establece y devuelve una conexion para q otras clases puedan trabajar con la base d datos.
    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
    
}
