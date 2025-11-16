// PruebaPool.java
package conexion;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class PruebaPool {

    public static void main(String[] args) {
        ConexionPool pool = new ConexionPool();

        // Conexión 1
        try (Connection con1 = pool.dataSource.getConnection();
             Statement stmt1 = con1.createStatement();
             ResultSet rs1 = stmt1.executeQuery("SELECT nombre FROM empleados")) {

            System.out.println("Conexión 1:");
            while (rs1.next()) {
                System.out.println(" - " + rs1.getString("nombre"));
            }
            System.out.println();

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Conexión 2
        try (Connection con2 = pool.dataSource.getConnection();
             Statement stmt2 = con2.createStatement();
             ResultSet rs2 = stmt2.executeQuery("SELECT nombre FROM empleados")) {

            System.out.println("Conexión 2:");
            while (rs2.next()) {
                System.out.println(" - " + rs2.getString("nombre"));
            }
            System.out.println();

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Conexión 3
        try (Connection con3 = pool.dataSource.getConnection();
             Statement stmt3 = con3.createStatement();
             ResultSet rs3 = stmt3.executeQuery("SELECT nombre FROM empleados")) {

            System.out.println("Conexión 3:");
            while (rs3.next()) {
                System.out.println(" - " + rs3.getString("nombre"));
            }
            System.out.println();

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Cerrar el pool correcto
        pool.dataSource.close();
    }
}
