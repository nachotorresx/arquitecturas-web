package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ClientesFacturado {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/integrador";

        String sql = """
            SELECT c.idCliente, c.nombre, SUM(fp.cantidad * p.valor) AS totalFacturado
            FROM Cliente c
            JOIN Factura f ON c.idCliente = f.idCliente
            JOIN Factura_Producto fp ON f.idFactura = fp.idFactura
            JOIN Producto p ON fp.idProducto = p.idProducto
            GROUP BY c.idCliente, c.nombre
            ORDER BY totalFacturado DESC
            """;

        try (Connection con = DriverManager.getConnection(url, "root", "root");
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("Clientes ordenados por facturación:");
            while (rs.next()) {
                System.out.println(rs.getInt("idCliente")
                        + " | " + rs.getString("nombre")
                        + " | total: " + rs.getDouble("totalFacturado"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}