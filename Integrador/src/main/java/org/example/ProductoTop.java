package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ProductoTop {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/integrador";

        String sql = """
            SELECT p.idProducto, p.nombre, SUM(fp.cantidad * p.valor) AS recaudacion
            FROM Factura_Producto fp
            JOIN Producto p ON fp.idProducto = p.idProducto
            GROUP BY p.idProducto, p.nombre
            ORDER BY recaudacion DESC
            LIMIT 1
            """;

        try (Connection con = DriverManager.getConnection(url, "root", "root");
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                System.out.println("Producto que más recaudó:");
                System.out.println("id: " + rs.getInt("idProducto")
                        + " | " + rs.getString("nombre")
                        + " | recaudación: " + rs.getDouble("recaudacion"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}