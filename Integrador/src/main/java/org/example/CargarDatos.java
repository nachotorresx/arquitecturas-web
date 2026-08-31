package org.example;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CargarDatos {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/integrador";

        try (Connection con = DriverManager.getConnection(url, "root", "root")) {

            // --- 1) CLIENTES ---
            CSVParser clientes = CSVFormat.DEFAULT.withHeader().parse(new FileReader("clientes.csv"));
            String sqlCliente = "INSERT INTO Cliente (idCliente, nombre, email) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlCliente)) {
                for (CSVRecord row : clientes) {
                    ps.setInt(1, Integer.parseInt(row.get("idCliente")));
                    ps.setString(2, row.get("nombre"));
                    ps.setString(3, row.get("email"));
                    ps.executeUpdate();
                }
            }
            System.out.println("Clientes cargados.");

            // --- 2) PRODUCTOS ---
            CSVParser productos = CSVFormat.DEFAULT.withHeader().parse(new FileReader("productos.csv"));
            String sqlProducto = "INSERT INTO Producto (idProducto, nombre, valor) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlProducto)) {
                for (CSVRecord row : productos) {
                    ps.setInt(1, Integer.parseInt(row.get("idProducto")));
                    ps.setString(2, row.get("nombre"));
                    ps.setFloat(3, Float.parseFloat(row.get("valor")));
                    ps.executeUpdate();
                }
            }
            System.out.println("Productos cargados.");

            // --- 3) FACTURAS ---
            CSVParser facturas = CSVFormat.DEFAULT.withHeader().parse(new FileReader("facturas.csv"));
            String sqlFactura = "INSERT INTO Factura (idFactura, idCliente) VALUES (?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlFactura)) {
                for (CSVRecord row : facturas) {
                    ps.setInt(1, Integer.parseInt(row.get("idFactura")));
                    ps.setInt(2, Integer.parseInt(row.get("idCliente")));
                    ps.executeUpdate();
                }
            }
            System.out.println("Facturas cargadas.");

            // --- 4) FACTURA_PRODUCTO ---
            CSVParser facturaProd = CSVFormat.DEFAULT.withHeader().parse(new FileReader("facturas-productos.csv"));
            String sqlFP = "INSERT INTO Factura_Producto (idFactura, idProducto, cantidad) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlFP)) {
                for (CSVRecord row : facturaProd) {
                    ps.setInt(1, Integer.parseInt(row.get("idFactura")));
                    ps.setInt(2, Integer.parseInt(row.get("idProducto")));
                    ps.setInt(3, Integer.parseInt(row.get("cantidad")));
                    ps.executeUpdate();
                }
            }
            System.out.println("Factura_Producto cargada.");

            System.out.println("Carga completa.");

        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }
}