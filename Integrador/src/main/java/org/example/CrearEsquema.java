package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class CrearEsquema {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/integrador";

        // Los 4 CREATE TABLE, EN ORDEN (padres primero por las FK)
        String[] tablas = {
                """
            CREATE TABLE IF NOT EXISTS Cliente (
                idCliente INT PRIMARY KEY,
                nombre VARCHAR(500),
                email VARCHAR(150)
            )
            """,
                """
            CREATE TABLE IF NOT EXISTS Producto (
                idProducto INT PRIMARY KEY,
                nombre VARCHAR(45),
                valor FLOAT
            )
            """,
                """
            CREATE TABLE IF NOT EXISTS Factura (
                idFactura INT PRIMARY KEY,
                idCliente INT,
                FOREIGN KEY (idCliente) REFERENCES Cliente(idCliente)
            )
            """,
                """
            CREATE TABLE IF NOT EXISTS Factura_Producto (
                idFactura INT,
                idProducto INT,
                cantidad INT,
                PRIMARY KEY (idFactura, idProducto),
                FOREIGN KEY (idFactura) REFERENCES Factura(idFactura),
                FOREIGN KEY (idProducto) REFERENCES Producto(idProducto)
            )
            """
        };

        try (Connection con = DriverManager.getConnection(url, "root", "root");
             Statement st = con.createStatement()) {
            for (String sql : tablas) {
                st.execute(sql);
            }
            System.out.println("Esquema creado.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}